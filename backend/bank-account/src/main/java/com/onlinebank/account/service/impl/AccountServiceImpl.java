package com.onlinebank.account.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.account.dto.AccountVO;
import com.onlinebank.account.dto.TransactionVO;
import com.onlinebank.account.entity.Account;
import com.onlinebank.account.entity.Transaction;
import com.onlinebank.account.mapper.AccountMapper;
import com.onlinebank.account.mapper.TransactionMapper;
import com.onlinebank.account.service.AccountService;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;

    @Override
    public List<AccountVO> listByUserId(Long userId) {
        List<Account> accounts = accountMapper.selectList(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, userId)
                .eq(Account::getDeleted, 0)
        );
        return BeanUtil.copyToList(accounts, AccountVO.class);
    }

    @Override
    public AccountVO getById(Long userId, Long id) {
        Account account = accountMapper.selectById(id);
        if (account == null || !account.getUserId().equals(userId)) {
            throw new BizException(ResultCode.ACCOUNT_NOT_FOUND);
        }
        return BeanUtil.copyProperties(account, AccountVO.class);
    }

    @Override
    public List<TransactionVO> listTransactions(Long userId, Long accountId, int page, int size) {
        Account account = accountMapper.selectById(accountId);
        if (account == null || !account.getUserId().equals(userId)) {
            throw new BizException(ResultCode.ACCOUNT_NOT_FOUND);
        }
        
        Page<Transaction> pageResult = transactionMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<Transaction>()
                .eq(Transaction::getFromAccount, account.getAccountNo())
                .or()
                .eq(Transaction::getToAccount, account.getAccountNo())
                .orderByDesc(Transaction::getCreatedAt)
        );
        return BeanUtil.copyToList(pageResult.getRecords(), TransactionVO.class);
    }
}
