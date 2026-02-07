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
import com.onlinebank.account.service.TransferService;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;
    private final PayeeMapper payeeMapper;

    private static final BigDecimal SINGLE_LIMIT = new BigDecimal("50000");

    @Override
    @Transactional
    public String transfer(Long userId, TransferRequest request) {
        // 限额校验
        if (request.getAmount().compareTo(SINGLE_LIMIT) > 0) {
            throw new BizException(ResultCode.TRANSFER_LIMIT_EXCEEDED);
        }

        // 查询付款账户（悲观锁）
        Account fromAcc = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getAccountNo, request.getFromAccount())
                .eq(Account::getUserId, userId)
        );
        if (fromAcc == null) {
            throw new BizException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        // 加锁重新读取，防止并发竞态
        fromAcc = accountMapper.selectForUpdate(fromAcc.getId());
        if (fromAcc.getStatus() != 1) {
            throw new BizException(ResultCode.ACCOUNT_FROZEN);
        }
        if (fromAcc.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BizException(ResultCode.BALANCE_NOT_ENOUGH);
        }

        // 生成交易流水号
        String txNo = "TX" + System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 8);

        // 原子扣款（带余额校验）
        int rows = accountMapper.deductBalance(fromAcc.getId(), request.getAmount());
        if (rows == 0) {
            throw new BizException(ResultCode.BALANCE_NOT_ENOUGH);
        }

        // 入账（如果是行内转账）
        Account toAcc = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getAccountNo, request.getToAccount())
        );
        if (toAcc != null) {
            accountMapper.addBalance(toAcc.getId(), request.getAmount());
        }

        // 记录交易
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

        return txNo;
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
