package com.onlinebank.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.ledger.dto.*;
import com.onlinebank.ledger.entity.GlAccount;
import com.onlinebank.ledger.entity.GlEntry;
import com.onlinebank.ledger.entity.GlJournal;
import com.onlinebank.ledger.mapper.GlAccountMapper;
import com.onlinebank.ledger.mapper.GlEntryMapper;
import com.onlinebank.ledger.mapper.GlJournalMapper;
import com.onlinebank.ledger.service.LedgerQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LedgerQueryServiceImpl implements LedgerQueryService {

    private final GlJournalMapper glJournalMapper;
    private final GlEntryMapper glEntryMapper;
    private final GlAccountMapper glAccountMapper;

    @Override
    public JournalVO getJournal(Long journalId) {
        GlJournal journal = glJournalMapper.selectById(journalId);
        if (journal == null) {
            throw new BizException(ResultCode.LEDGER_JOURNAL_NOT_FOUND);
        }
        List<GlEntry> entries = glEntryMapper.findByJournalId(journalId);
        return buildJournalVO(journal, entries);
    }

    @Override
    public Page<GlJournal> listJournals(String bizType, String bizId, LocalDate startDate, LocalDate endDate, int page, int size) {
        LambdaQueryWrapper<GlJournal> wrapper = new LambdaQueryWrapper<GlJournal>()
                .eq(StringUtils.hasText(bizType), GlJournal::getBizType, bizType)
                .eq(StringUtils.hasText(bizId), GlJournal::getBizId, bizId)
                .ge(startDate != null, GlJournal::getPostDate, startDate)
                .le(endDate != null, GlJournal::getPostDate, endDate)
                .orderByDesc(GlJournal::getCreatedAt);
        return glJournalMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public List<GlAccount> listAccounts() {
        return glAccountMapper.selectList(new LambdaQueryWrapper<GlAccount>()
                .orderByAsc(GlAccount::getAccountCode));
    }

    @Override
    public TrialBalanceVO getTrialBalance() {
        List<GlAccount> accounts = listAccounts();
        List<TrialBalanceLineVO> lines = new ArrayList<>();
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        for (GlAccount account : accounts) {
            BigDecimal debit = glEntryMapper.totalDebitByGlAccount(account.getId());
            BigDecimal credit = glEntryMapper.totalCreditByGlAccount(account.getId());
            TrialBalanceLineVO line = new TrialBalanceLineVO();
            line.setAccountCode(account.getAccountCode());
            line.setAccountName(account.getAccountName());
            line.setAccountType(account.getAccountType());
            line.setDebitTotal(debit);
            line.setCreditTotal(credit);
            line.setBalance(debit.subtract(credit));
            lines.add(line);
            totalDebit = totalDebit.add(debit);
            totalCredit = totalCredit.add(credit);
        }

        TrialBalanceVO vo = new TrialBalanceVO();
        vo.setLines(lines);
        vo.setTotalDebit(totalDebit);
        vo.setTotalCredit(totalCredit);
        vo.setBalanced(totalDebit.compareTo(totalCredit) == 0);
        return vo;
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
