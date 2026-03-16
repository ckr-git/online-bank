package com.onlinebank.account.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.dto.PayeeRequest;
import com.onlinebank.account.dto.TransferRequest;
import com.onlinebank.account.entity.Account;
import com.onlinebank.account.entity.Payee;
import com.onlinebank.account.entity.Transaction;
import com.onlinebank.account.mapper.AccountMapper;
import com.onlinebank.account.mapper.PayeeMapper;
import com.onlinebank.account.mapper.TransactionMapper;
import com.onlinebank.account.client.RiskServiceClient;
import com.onlinebank.account.client.dto.RiskEvaluateRequest;
import com.onlinebank.account.client.dto.RiskEvaluateResponse;
import com.onlinebank.account.service.TransferService;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.outbox.OutboxRepository;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;
    private final PayeeMapper payeeMapper;
    private final OutboxRepository outboxRepository;
    private final RiskServiceClient riskServiceClient;

    private static final BigDecimal SINGLE_LIMIT = new BigDecimal("50000");

    @Override
    @Transactional
    public String transfer(Long userId, TransferRequest request) {
        if (request.getAmount().compareTo(SINGLE_LIMIT) > 0) {
            throw new BizException(ResultCode.TRANSFER_LIMIT_EXCEEDED);
        }

        // Risk check before acquiring row locks
        RiskEvaluateRequest riskReq = new RiskEvaluateRequest();
        riskReq.setRequestId(UUID.randomUUID().toString());
        riskReq.setBizType("TRANSFER");
        riskReq.setUserId(userId);
        riskReq.setAmount(request.getAmount());
        Result<RiskEvaluateResponse> riskResult = riskServiceClient.evaluate(riskReq);
        RiskEvaluateResponse riskDecision = riskResult.getData();

        if ("REJECT".equals(riskDecision.getDecision())) {
            throw new BizException(ResultCode.TRANSFER_RISK_REJECTED);
        }
        if ("REVIEW".equals(riskDecision.getDecision())) {
            log.info("Transfer requires manual review for userId={}, amount={}, rules={}",
                    userId, request.getAmount(), riskDecision.getMatchedRules());
            // Create pending transfer record and start workflow
            String txNo = "TX" + System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 8);
            outboxRepository.save("TRANSFER", txNo, "WORKFLOW_START_REQUEST", Map.of(
                    "definitionName", "HIGH_VALUE_TRANSFER",
                    "bizType", "TRANSFER",
                    "bizId", txNo,
                    "initiatorId", userId
            ));
            return txNo;
        }

        // PASS — proceed with normal transfer
        Account fromAcc = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getAccountNo, request.getFromAccount())
                .eq(Account::getUserId, userId)
        );
        if (fromAcc == null) {
            throw new BizException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        fromAcc = accountMapper.selectForUpdate(fromAcc.getId());
        if (fromAcc.getStatus() != 1) {
            throw new BizException(ResultCode.ACCOUNT_FROZEN);
        }
        if (fromAcc.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BizException(ResultCode.BALANCE_NOT_ENOUGH);
        }

        String txNo = "TX" + System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 8);

        int rows = accountMapper.deductBalance(fromAcc.getId(), request.getAmount());
        if (rows == 0) {
            throw new BizException(ResultCode.BALANCE_NOT_ENOUGH);
        }

        Account toAcc = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getAccountNo, request.getToAccount())
        );
        if (toAcc != null) {
            accountMapper.addBalance(toAcc.getId(), request.getAmount());
        }

        Transaction tx = new Transaction();
        tx.setId(IdUtil.getSnowflakeNextId());
        tx.setTxNo(txNo);
        tx.setFromAccount(request.getFromAccount());
        tx.setToAccount(request.getToAccount());
        tx.setAmount(request.getAmount());
        tx.setTxType(1);
        tx.setStatus(2);
        tx.setRemark(request.getRemark());
        tx.setCreatedAt(LocalDateTime.now());
        transactionMapper.insert(tx);

        outboxRepository.save("TRANSFER", txNo, "TRANSFER_SUCCESS", Map.of(
                "userId", userId,
                "txNo", txNo,
                "fromAccount", request.getFromAccount(),
                "payeeName", request.getToAccount(),
                "toAccount", request.getToAccount(),
                "amount", request.getAmount()
        ));

        return txNo;
    }

    @Override
    @Transactional
    public void onApproved(String txNo) {
        log.info("Transfer approved via workflow: {}", txNo);
    }

    @Override
    @Transactional
    public void onRejected(String txNo) {
        log.info("Transfer rejected via workflow: {}", txNo);
    }

    @Override
    public List<Payee> listPayees(Long userId) {
        return payeeMapper.selectList(
            new LambdaQueryWrapper<Payee>().eq(Payee::getUserId, userId)
        );
    }

    @Override
    public Long addPayee(Long userId, PayeeRequest request) {
        Payee payee = new Payee();
        payee.setId(IdUtil.getSnowflakeNextId());
        payee.setUserId(userId);
        payee.setPayeeName(request.getPayeeName());
        payee.setPayeeAccount(request.getPayeeAccount());
        payee.setBankName(request.getBankName());
        payee.setCreatedAt(LocalDateTime.now());
        payeeMapper.insert(payee);
        return payee.getId();
    }

    @Override
    public void deletePayee(Long userId, Long payeeId) {
        payeeMapper.delete(
            new LambdaQueryWrapper<Payee>()
                .eq(Payee::getId, payeeId)
                .eq(Payee::getUserId, userId)
        );
    }
}
