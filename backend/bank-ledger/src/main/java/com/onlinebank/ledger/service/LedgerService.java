package com.onlinebank.ledger.service;

import com.onlinebank.ledger.dto.JournalVO;
import com.onlinebank.ledger.dto.PostLedgerRequest;

public interface LedgerService {
    JournalVO post(PostLedgerRequest request, Long operatorId);
    JournalVO reverseJournal(Long journalId, String reason, Long operatorId);
}
