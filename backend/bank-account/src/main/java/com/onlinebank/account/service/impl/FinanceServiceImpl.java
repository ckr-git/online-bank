package com.onlinebank.account.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.dto.FinanceBuyRequest;
import com.onlinebank.account.dto.FinanceHoldingVO;
import com.onlinebank.account.dto.FinanceProductVO;
import com.onlinebank.account.entity.FinanceHolding;
import com.onlinebank.account.entity.FinanceProduct;
import com.onlinebank.account.mapper.AccountMapper;
import com.onlinebank.account.mapper.FinanceHoldingMapper;
import com.onlinebank.account.mapper.FinanceProductMapper;
import com.onlinebank.account.service.FinanceService;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.outbox.OutboxRepository;
import com.onlinebank.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final FinanceProductMapper productMapper;
    private final FinanceHoldingMapper holdingMapper;
    private final AccountMapper accountMapper;
    private final OutboxRepository outboxRepository;

    private static final Map<Integer, String> RISK_LEVEL_MAP = Map.of(
        1, "R1-低风险", 2, "R2-中低风险", 3, "R3-中风险", 4, "R4-中高风险"
    );
    private static final Map<Integer, String> PRODUCT_TYPE_MAP = Map.of(
        1, "货币基金", 2, "债券基金", 3, "混合基金", 4, "股票基金"
    );
    private static final Map<Integer, String> STATUS_MAP = Map.of(
        1, "在售", 2, "停售"
    );
    private static final Map<Integer, String> HOLDING_STATUS_MAP = Map.of(
        1, "持有中", 2, "已赎回"
    );

    @Override
    public List<FinanceProductVO> listProducts() {
        List<FinanceProduct> products = productMapper.selectList(
            new LambdaQueryWrapper<FinanceProduct>()
                .eq(FinanceProduct::getStatus, 1)
                .eq(FinanceProduct::getDeleted, 0)
                .orderByAsc(FinanceProduct::getRiskLevel)
        );
        return products.stream().map(this::toProductVO).collect(Collectors.toList());
    }

    @Override
    public FinanceProductVO getProduct(Long productId) {
        FinanceProduct product = productMapper.selectById(productId);
        if (product == null) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        return toProductVO(product);
    }

    @Override
    @Transactional
    public Long buy(Long userId, FinanceBuyRequest request) {
        FinanceProduct product = productMapper.selectById(request.getProductId());
        if (product == null || product.getStatus() != 1) {
            throw new BizException(ResultCode.PRODUCT_NOT_AVAILABLE);
        }
        if (request.getAmount().compareTo(product.getMinAmount()) < 0) {
            throw new BizException(ResultCode.AMOUNT_BELOW_MINIMUM);
        }

        com.onlinebank.account.entity.Account account = accountMapper.selectForUpdate(request.getAccountId());
        if (account == null || !account.getUserId().equals(userId)) {
            throw new BizException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        int rows = accountMapper.deductBalance(request.getAccountId(), request.getAmount());
        if (rows == 0) {
            throw new BizException(ResultCode.BALANCE_NOT_ENOUGH);
        }

        BigDecimal shares = request.getAmount();

        FinanceHolding holding = new FinanceHolding();
        holding.setId(IdUtil.getSnowflakeNextId());
        holding.setUserId(userId);
        holding.setAccountId(request.getAccountId());
        holding.setProductId(request.getProductId());
        holding.setAmount(request.getAmount());
        holding.setShares(shares);
        holding.setBuyDate(LocalDate.now());
        holding.setStatus(1);
        holdingMapper.insert(holding);

        outboxRepository.save("FINANCE", holding.getId().toString(), "FINANCE_PURCHASED", Map.of(
                "userId", userId,
                "holdingId", holding.getId(),
                "productId", request.getProductId(),
                "productName", product.getProductName(),
                "amount", request.getAmount()
        ));

        return holding.getId();
    }

    @Override
    public List<FinanceHoldingVO> listHoldings(Long userId) {
        List<FinanceHolding> holdings = holdingMapper.selectList(
            new LambdaQueryWrapper<FinanceHolding>()
                .eq(FinanceHolding::getUserId, userId)
                .eq(FinanceHolding::getDeleted, 0)
                .orderByDesc(FinanceHolding::getCreatedAt)
        );
        return holdings.stream().map(this::toHoldingVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void redeem(Long userId, Long holdingId) {
        FinanceHolding holding = holdingMapper.selectForUpdate(holdingId);
        if (holding == null || !holding.getUserId().equals(userId)) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        if (holding.getStatus() != 1) {
            throw new BizException(ResultCode.HOLDING_ALREADY_REDEEMED);
        }

        BigDecimal redeemAmount = holding.getAmount();
        FinanceProduct product = productMapper.selectById(holding.getProductId());
        if (product != null) {
            BigDecimal avgRate = product.getExpectedRateMin()
                .add(product.getExpectedRateMax())
                .divide(new BigDecimal("2"), 4, RoundingMode.HALF_UP);
            long days = ChronoUnit.DAYS.between(holding.getBuyDate(), LocalDate.now());
            BigDecimal profit = holding.getAmount()
                .multiply(avgRate)
                .multiply(new BigDecimal(days))
                .divide(new BigDecimal("365"), 2, RoundingMode.HALF_UP);
            redeemAmount = redeemAmount.add(profit);
        }

        accountMapper.addBalance(holding.getAccountId(), redeemAmount);

        holding.setStatus(2);
        holdingMapper.updateById(holding);

        outboxRepository.save("FINANCE", holdingId.toString(), "FINANCE_REDEEMED", Map.of(
                "userId", userId,
                "holdingId", holdingId,
                "amount", redeemAmount
        ));
    }

    private FinanceProductVO toProductVO(FinanceProduct product) {
        FinanceProductVO vo = BeanUtil.copyProperties(product, FinanceProductVO.class);
        vo.setRiskLevelName(RISK_LEVEL_MAP.get(product.getRiskLevel()));
        vo.setProductTypeName(PRODUCT_TYPE_MAP.get(product.getProductType()));
        vo.setStatusName(STATUS_MAP.get(product.getStatus()));
        return vo;
    }

    private FinanceHoldingVO toHoldingVO(FinanceHolding holding) {
        FinanceHoldingVO vo = BeanUtil.copyProperties(holding, FinanceHoldingVO.class);
        vo.setStatusName(HOLDING_STATUS_MAP.get(holding.getStatus()));

        FinanceProduct product = productMapper.selectById(holding.getProductId());
        if (product != null) {
            vo.setProductCode(product.getProductCode());
            vo.setProductName(product.getProductName());
            vo.setRiskLevelName(RISK_LEVEL_MAP.get(product.getRiskLevel()));

            BigDecimal avgRate = product.getExpectedRateMin()
                .add(product.getExpectedRateMax())
                .divide(new BigDecimal("2"), 4, RoundingMode.HALF_UP);
            long days = ChronoUnit.DAYS.between(holding.getBuyDate(), LocalDate.now());
            BigDecimal profit = holding.getAmount()
                .multiply(avgRate)
                .multiply(new BigDecimal(days))
                .divide(new BigDecimal("365"), 2, RoundingMode.HALF_UP);
            vo.setProfit(profit);
            vo.setCurrentValue(holding.getAmount().add(profit));
        }
        return vo;
    }
}
