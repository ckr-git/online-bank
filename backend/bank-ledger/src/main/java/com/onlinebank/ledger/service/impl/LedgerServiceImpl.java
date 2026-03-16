package com.onlinebank.ledger.service.impl;

import cn.hutool.core.util.IdUtil;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.idempotency.IdempotencyService;
import com.onlinebank.common.outbox.OutboxRepository;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.ledger.dto.*;
import com.onlinebank.ledger.entity.BalanceProjection;
import com.onlinebank.ledger.entity.GlAccount;
import com.onlinebank.ledger.entity.GlEntry;
import com.onlinebank.ledger.entity.GlJournal;
import com.onlinebank.ledger.mapper.BalanceProjectionMapper;
import com.onlinebank.ledger.mapper.GlAccountMapper;
import com.onlinebank.ledger.mapper.GlEntryMapper;
import com.onlinebank.ledger.mapper.GlJournalMapper;
import com.onlinebank.ledger.service.LedgerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LedgerServiceImpl implements LedgerService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final GlJournalMapper glJournalMapper;
    private final GlEntryMapper glEntryMapper;
    private final GlAccountMapper glAccountMapper;
    private final BalanceProjectionMapper balanceProjectionMapper;
    private final IdempotencyService idempotencyService;
    private final OutboxRepository outboxRepository;

    @Override
    @Transactional
    public JournalVO post(PostLedgerRequest request, Long operatorId) {
        idempotencyService.check("LEDGER_POST", request.getEventId());

        // Check if already posted (idempotent)
        GlJournal existing = glJournalMapper.findByEventId(request.getEventId());
        if (existing != null) {
            return buildJournalVO(existing);
        }

        // Create journal
        GlJournal journal = new GlJournal();
        journal.setJournalNo("JNL" + LocalDate.now().format(DATE_FMT) + IdUtil.getSnowflakeNextId());
        journal.setEventId(request.getEventId());
        journal.setBizType(request.getBizType());
        journal.setBizId(request.getBizId());
        journal.setPostDate(LocalDate.now());
        journal.setMemo(request.getMemo());
        journal.setStatus("POSTED");
        journal.setCreatedBy(operatorId);
        journal.setCreatedAt(LocalDateTime.now());
        glJournalMapper.insertJournal(journal);

        // Pre-validate: resolve accounts and verify debit == credit BEFORE any INSERT
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        List<GlAccount> resolvedAccounts = new ArrayList<>();

        for (LedgerEntryDTO dto : request.getEntries()) {
            GlAccount glAccount = glAccountMapper.findByCode(dto.getGlAccountCode());
            if (glAccount == null) {
                throw new BizException(ResultCode.LEDGER_ACCOUNT_NOT_FOUND);
            }
            resolvedAccounts.add(glAccount);
            totalDebit = totalDebit.add(dto.getDebitAmount() != null ? dto.getDebitAmount() : BigDecimal.ZERO);
            totalCredit = totalCredit.add(dto.getCreditAmount() != null ? dto.getCreditAmount() : BigDecimal.ZERO);
        }

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new BizException(ResultCode.LEDGER_IMBALANCED);
        }

        // All validated — now persist entries
        List<GlEntry> entries = new ArrayList<>();
        for (int i = 0; i < request.getEntries().size(); i++) {
            LedgerEntryDTO dto = request.getEntries().get(i);
            GlAccount glAccount = resolvedAccounts.get(i);

            BigDecimal debit = dto.getDebitAmount() != null ? dto.getDebitAmount() : BigDecimal.ZERO;
            BigDecimal credit = dto.getCreditAmount() != null ? dto.getCreditAmount() : BigDecimal.ZERO;

            GlEntry entry = new GlEntry();
            entry.setJournalId(journal.getId());
            entry.setGlAccountId(glAccount.getId());
            entry.setDebitAmount(debit);
            entry.setCreditAmount(credit);
            entry.setCurrency("CNY");
            entry.setSummary(dto.getSummary());
            entry.setCreatedAt(LocalDateTime.now());
            glEntryMapper.insertEntry(entry);
            entries.add(entry);
        }

        // Update balance projections
        for (GlEntry entry : entries) {
            BigDecimal delta = entry.getDebitAmount().subtract(entry.getCreditAmount());
            updateProjection(0L, entry.getGlAccountId(), delta);
        }

        outboxRepository.save("LEDGER", journal.getId().toString(), "JOURNAL_POSTED", journal);

        log.info("Journal posted: journalNo={}, bizType={}, bizId={}, amount={}",
                journal.getJournalNo(), request.getBizType(), request.getBizId(), totalDebit);

        JournalVO vo = buildJournalVO(journal, entries);
        return idempotencyService.storeSuccess(request.getEventId(), "LEDGER_POST", operatorId, vo);
    }

    @Override
    @Transactional
    public JournalVO reverseJournal(Long journalId, String reason, Long operatorId) {
        GlJournal original = glJournalMapper.selectById(journalId);
        if (original == null) {
            throw new BizException(ResultCode.LEDGER_JOURNAL_NOT_FOUND);
        }
        if ("REVERSED".equals(original.getStatus())) {
            throw new BizException(ResultCode.LEDGER_ALREADY_REVERSED);
        }

        List<GlEntry> originalEntries = glEntryMapper.findByJournalId(journalId);

        // Create reversing journal
        GlJournal reversal = new GlJournal();
        reversal.setJournalNo("REV" + LocalDate.now().format(DATE_FMT) + IdUtil.getSnowflakeNextId());
        reversal.setEventId("REV_" + original.getEventId());
        reversal.setBizType(original.getBizType());
        reversal.setBizId(original.getBizId());
        reversal.setPostDate(LocalDate.now());
        reversal.setMemo("冲销: " + reason);
        reversal.setStatus("POSTED");
        reversal.setCreatedBy(operatorId);
        reversal.setCreatedAt(LocalDateTime.now());
        glJournalMapper.insertJournal(reversal);

        // Create mirror entries (swap debit/credit)
        List<GlEntry> reversalEntries = new ArrayList<>();
        for (GlEntry orig : originalEntries) {
            GlEntry rev = new GlEntry();
            rev.setJournalId(reversal.getId());
            rev.setGlAccountId(orig.getGlAccountId());
            rev.setDebitAmount(orig.getCreditAmount());
            rev.setCreditAmount(orig.getDebitAmount());
            rev.setCurrency(orig.getCurrency());
            rev.setSummary("冲销: " + orig.getSummary());
            rev.setCreatedAt(LocalDateTime.now());
            glEntryMapper.insertEntry(rev);
            reversalEntries.add(rev);

            BigDecimal delta = rev.getDebitAmount().subtract(rev.getCreditAmount());
            updateProjection(0L, rev.getGlAccountId(), delta);
        }

        // Mark original as reversed
        original.setStatus("REVERSED");
        glJournalMapper.updateById(original);

        log.info("Journal reversed: originalId={}, reversalNo={}", journalId, reversal.getJournalNo());
        return buildJournalVO(reversal, reversalEntries);
    }

    private void updateProjection(Long accountId, Long glAccountId, BigDecimal delta) {
        if (delta.compareTo(BigDecimal.ZERO) == 0) return;
        balanceProjectionMapper.initializeProjection(accountId, glAccountId);
        for (int attempt = 0; attempt < 3; attempt++) {
            BalanceProjection bp = balanceProjectionMapper.findByAccountAndGl(accountId, glAccountId);
            if (bp == null) return;
            int updated = balanceProjectionMapper.updateBalanceOptimistic(accountId, glAccountId, delta, bp.getVersion());
            if (updated > 0) return;
        }
        throw new BizException(ResultCode.LEDGER_BALANCE_CONFLICT);
    }

    private JournalVO buildJournalVO(GlJournal journal) {
        List<GlEntry> entries = glEntryMapper.findByJournalId(journal.getId());
        return buildJournalVO(journal, entries);
    }

    private JournalVO buildJournalVO(GlJournal journal, List<GlEntry> entries) {
        JournalVO vo = new JournalVO();
        vo.setJournalId(journal.getId());
        vo.setJournalNo(journal.getJournalNo());
        vo.setBizType(journal.getBizType());
        vo.setBizId(journal.getBizId());
        vo.setPostDate(journal.getPostDate());
        vo.setMemo(journal.getMemo());
        vo.setStatus(journal.getStatus());
        vo.setCreatedAt(journal.getCreatedAt());

        List<EntryVO> entryVOs = new ArrayList<>();
        for (GlEntry entry : entries) {
            EntryVO ev = new EntryVO();
            ev.setEntryId(entry.getId());
            GlAccount account = glAccountMapper.selectById(entry.getGlAccountId());
            if (account != null) {
                ev.setAccountCode(account.getAccountCode());
                ev.setAccountName(account.getAccountName());
            }
            ev.setDebitAmount(entry.getDebitAmount());
            ev.setCreditAmount(entry.getCreditAmount());
            ev.setSummary(entry.getSummary());
            entryVOs.add(ev);
        }
        vo.setEntries(entryVOs);
        return vo;
    }
}
