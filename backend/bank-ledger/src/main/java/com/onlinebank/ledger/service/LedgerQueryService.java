package com.onlinebank.ledger.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.ledger.dto.JournalVO;
import com.onlinebank.ledger.dto.TrialBalanceVO;
import com.onlinebank.ledger.entity.GlAccount;
import com.onlinebank.ledger.entity.GlJournal;

import java.time.LocalDate;
import java.util.List;

public interface LedgerQueryService {
    JournalVO getJournal(Long journalId);
    Page<GlJournal> listJournals(String bizType, String bizId, LocalDate startDate, LocalDate endDate, int page, int size);
    List<GlAccount> listAccounts();
    TrialBalanceVO getTrialBalance();
}
