package com.onlinebank.ledger.saga;

import com.onlinebank.common.saga.SagaEventListener;
import com.onlinebank.common.saga.SagaStepDispatcher;
import com.onlinebank.ledger.dto.LedgerEntryDTO;
import com.onlinebank.ledger.dto.PostLedgerRequest;
import com.onlinebank.ledger.service.LedgerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "saga.transfer.ledger", consumerGroup = "saga-ledger-transfer-group")
public class LedgerPostStepHandler implements RocketMQListener<String>, SagaEventListener {

    private final LedgerService ledgerService;
    private final SagaStepDispatcher sagaStepDispatcher;

    @Override
    public String sagaType() { return "*"; }

    @Override
    public String stepName() { return "CREATE_LEDGER_ENTRY"; }

    @Override
    public Map<String, Object> execute(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload) {
        String bizType = payload.get("bizType") != null ? payload.get("bizType").toString() : "TRANSFER";
        String bizId = payload.get("bizId") != null ? payload.get("bizId").toString() : sagaInstanceId.toString();
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());

        LedgerEntryDTO debitEntry = new LedgerEntryDTO();
        debitEntry.setGlAccountCode("1001");
        debitEntry.setDebitAmount(amount);
        debitEntry.setCreditAmount(BigDecimal.ZERO);
        debitEntry.setSummary("Saga " + bizType + " debit");

        LedgerEntryDTO creditEntry = new LedgerEntryDTO();
        creditEntry.setGlAccountCode("2001");
        creditEntry.setDebitAmount(BigDecimal.ZERO);
        creditEntry.setCreditAmount(amount);
        creditEntry.setSummary("Saga " + bizType + " credit");

        PostLedgerRequest request = new PostLedgerRequest();
        request.setEventId("SAGA-" + sagaInstanceId + "-" + stepOrder);
        request.setBizType(bizType);
        request.setBizId(bizId);
        request.setMemo("Saga ledger entry: " + bizType + " #" + bizId);
        request.setEntries(List.of(debitEntry, creditEntry));

        var journal = ledgerService.post(request, 0L);
        return Map.of("journalId", journal.getJournalId());
    }

    @Override
    public Map<String, Object> compensate(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload) {
        if (payload.containsKey("journalId")) {
            Long journalId = ((Number) payload.get("journalId")).longValue();
            ledgerService.reverseJournal(journalId, "SAGA_COMPENSATION", 0L);
        }
        return Map.of("reversed", true);
    }

    @Override
    public void onMessage(String message) {
        sagaStepDispatcher.dispatch(this, message);
    }
}
