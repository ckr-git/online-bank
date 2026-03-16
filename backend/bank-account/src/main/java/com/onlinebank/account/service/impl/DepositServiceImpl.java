package com.onlinebank.account.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.dto.DepositRequest;
import com.onlinebank.account.dto.DepositVO;
import com.onlinebank.account.entity.Account;
import com.onlinebank.account.entity.Deposit;
import com.onlinebank.account.mapper.AccountMapper;
import com.onlinebank.account.mapper.DepositMapper;
import com.onlinebank.account.service.DepositService;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.outbox.OutboxRepository;
import com.onlinebank.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepositServiceImpl implements DepositService {

    private final DepositMapper depositMapper;
    private final AccountMapper accountMapper;
    private final OutboxRepository outboxRepository;

    private static final Map<Integer, BigDecimal> RATE_MAP = Map.of(
        3, new BigDecimal("0.011"),
        6, new BigDecimal("0.013"),
        12, new BigDecimal("0.015"),
        36, new BigDecimal("0.020")
    );

    @Override
    @Transactional
    public Long create(Long userId, DepositRequest request) {
        Account account = accountMapper.selectForUpdate(request.getAccountId());
        if (account == null || !account.getUserId().equals(userId)) {
            throw new BizException(ResultCode.ACCOUNT_NOT_FOUND);
        }
        BigDecimal rate = RATE_MAP.get(request.getTerm());
        if (rate == null) {
            throw new BizException(ResultCode.PARAM_ERROR);
        }

        int rows = accountMapper.deductBalance(request.getAccountId(), request.getAmount());
        if (rows == 0) {
            throw new BizException(ResultCode.BALANCE_NOT_ENOUGH);
        }

        Deposit deposit = new Deposit();
        deposit.setId(IdUtil.getSnowflakeNextId());
        deposit.setUserId(userId);
        deposit.setAccountId(request.getAccountId());
        deposit.setAmount(request.getAmount());
        deposit.setTerm(request.getTerm());
        deposit.setRate(rate);
        deposit.setStartDate(LocalDate.now());
        deposit.setEndDate(LocalDate.now().plusMonths(request.getTerm()));
        deposit.setStatus(1);
        depositMapper.insert(deposit);

        outboxRepository.save("DEPOSIT", deposit.getId().toString(), "DEPOSIT_CREATED", Map.of(
                "userId", userId,
                "depositId", deposit.getId(),
                "amount", deposit.getAmount(),
                "term", deposit.getTerm(),
                "rate", rate
        ));

        return deposit.getId();
    }

    @Override
    public List<DepositVO> listByUser(Long userId) {
        List<Deposit> deposits = depositMapper.selectList(
            new LambdaQueryWrapper<Deposit>()
                .eq(Deposit::getUserId, userId)
                .eq(Deposit::getDeleted, 0)
                .orderByDesc(Deposit::getCreatedAt)
        );
        return deposits.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public DepositVO getById(Long userId, Long depositId) {
        Deposit deposit = depositMapper.selectById(depositId);
        if (deposit == null || !deposit.getUserId().equals(userId)) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        return toVO(deposit);
    }

    @Override
    @Transactional
    public void withdraw(Long userId, Long depositId) {
        Deposit deposit = depositMapper.selectForUpdate(depositId);
        if (deposit == null || !deposit.getUserId().equals(userId)) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        if (deposit.getStatus() != 1) {
            throw new BizException(ResultCode.DEPOSIT_ALREADY_WITHDRAWN);
        }

        BigDecimal interest = calcInterest(deposit);
        BigDecimal totalReturn = deposit.getAmount().add(interest);
        accountMapper.addBalance(deposit.getAccountId(), totalReturn);

        deposit.setStatus(3);
        depositMapper.updateById(deposit);

        outboxRepository.save("DEPOSIT", deposit.getId().toString(), "DEPOSIT_WITHDRAWN", Map.of(
                "userId", userId,
                "depositId", deposit.getId(),
                "amount", totalReturn
        ));
    }

    private DepositVO toVO(Deposit deposit) {
        DepositVO vo = BeanUtil.copyProperties(deposit, DepositVO.class);
        Account account = accountMapper.selectById(deposit.getAccountId());
        if (account != null) {
            vo.setAccountNo(account.getAccountNo());
        }
        vo.setExpectedInterest(calcExpectedInterest(deposit));
        return vo;
    }

    private BigDecimal calcExpectedInterest(Deposit deposit) {
        return deposit.getAmount()
            .multiply(deposit.getRate())
            .multiply(new BigDecimal(deposit.getTerm()))
            .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcInterest(Deposit deposit) {
        if (LocalDate.now().isBefore(deposit.getEndDate())) {
            BigDecimal currentRate = new BigDecimal("0.002");
            long days = java.time.temporal.ChronoUnit.DAYS.between(deposit.getStartDate(), LocalDate.now());
            return deposit.getAmount()
                .multiply(currentRate)
                .multiply(new BigDecimal(days))
                .divide(new BigDecimal("365"), 2, RoundingMode.HALF_UP);
        }
        return calcExpectedInterest(deposit);
    }
}
