package com.onlinebank.account.service;

import com.onlinebank.account.dto.PayeeRequest;
import com.onlinebank.account.dto.TransferRequest;
import com.onlinebank.account.entity.Payee;
import java.util.List;

public interface TransferService {
    String transfer(Long userId, TransferRequest request);
    List<Payee> listPayees(Long userId);
    Long addPayee(Long userId, PayeeRequest request);
    void deletePayee(Long userId, Long payeeId);
    void onApproved(String bizId);
    void onRejected(String bizId);
}
