package com.onlinebank.account.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.dto.*;
import com.onlinebank.account.entity.CreditBill;
import com.onlinebank.account.entity.CreditCard;
import com.onlinebank.account.mapper.CreditBillMapper;
import com.onlinebank.account.mapper.CreditCardMapper;
import com.onlinebank.account.client.RiskServiceClient;
import com.onlinebank.account.client.dto.RiskEvaluateRequest;
import com.onlinebank.account.client.dto.RiskEvaluateResponse;
import com.onlinebank.account.service.CreditCardService;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.outbox.OutboxRepository;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.security.SecureRandom;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreditCardServiceImpl implements CreditCardService {

    private final CreditCardMapper cardMapper;
    private final CreditBillMapper billMapper;
    private final OutboxRepository outboxRepository;
    private final RiskServiceClient riskServiceClient;

    private static final Map<Integer, String> CARD_TYPE_MAP = Map.of(
        1, "普卡", 2, "金卡", 3, "白金卡"
    );
    private static final Map<Integer, BigDecimal> CARD_LIMIT_MAP = Map.of(
        1, new BigDecimal("10000"),
        2, new BigDecimal("50000"),
        3, new BigDecimal("200000")
    );
    private static final Map<Integer, String> STATUS_MAP = Map.of(
        1, "审核中", 2, "正常", 3, "冻结", 4, "注销"
    );
    private static final Map<Integer, String> BILL_STATUS_MAP = Map.of(
        1, "未出账", 2, "待还款", 3, "已还清", 4, "逾期"
    );

    @Override
    @Transactional
    public Long apply(Long userId, CreditCardApplyRequest request) {
        BigDecimal limit = CARD_LIMIT_MAP.get(request.getCardType());
        if (limit == null) {
            throw new BizException(ResultCode.PARAM_ERROR);
        }

        // Risk check before creating card record
        RiskEvaluateRequest riskReq = new RiskEvaluateRequest();
        riskReq.setRequestId(UUID.randomUUID().toString());
        riskReq.setBizType("CREDIT_CARD");
        riskReq.setUserId(userId);
        riskReq.setAmount(limit);
        Result<RiskEvaluateResponse> riskResult = riskServiceClient.evaluate(riskReq);
        RiskEvaluateResponse riskDecision = riskResult.getData();

        if ("REJECT".equals(riskDecision.getDecision())) {
            throw new BizException(ResultCode.PARAM_ERROR);
        }

        CreditCard card = new CreditCard();
        card.setId(IdUtil.getSnowflakeNextId());
        card.setUserId(userId);
        card.setCardNo(generateCardNo());
        card.setCardType(request.getCardType());
        card.setCreditLimit(limit);
        card.setAvailableLimit(limit);
        card.setBillDay(6);
        card.setDueDay(25);
        card.setStatus(1);
        card.setApplyDate(LocalDate.now());
        cardMapper.insert(card);

        outboxRepository.save("CREDIT_CARD", card.getId().toString(), "WORKFLOW_START_REQUEST", Map.of(
                "definitionName", "CARD_APPROVAL",
                "bizType", "CREDIT_CARD",
                "bizId", card.getId().toString(),
                "initiatorId", userId
        ));

        outboxRepository.save("CREDIT_CARD", card.getId().toString(), "CARD_SUBMITTED", Map.of(
                "userId", userId,
                "cardId", card.getId(),
                "cardType", card.getCardType(),
                "creditLimit", limit
        ));

        return card.getId();
    }

    @Override
    @Transactional
    public void onApproved(String cardId) {
        CreditCard card = cardMapper.selectById(Long.parseLong(cardId));
        if (card == null) {
            log.warn("CreditCard not found for approval: {}", cardId);
            return;
        }
        card.setStatus(2);
        card.setApproveDate(LocalDate.now());
        cardMapper.updateById(card);

        outboxRepository.save("CREDIT_CARD", cardId, "CARD_APPROVED", Map.of(
                "userId", card.getUserId(),
                "cardNo", card.getCardNo(),
                "cardType", card.getCardType(),
                "creditLimit", card.getCreditLimit()
        ));
        log.info("CreditCard approved: {}", cardId);
    }

    @Override
    @Transactional
    public void onRejected(String cardId) {
        CreditCard card = cardMapper.selectById(Long.parseLong(cardId));
        if (card == null) return;
        card.setStatus(4);
        cardMapper.updateById(card);

        outboxRepository.save("CREDIT_CARD", cardId, "CARD_REJECTED", Map.of(
                "userId", card.getUserId(),
                "cardId", cardId
        ));
        log.info("CreditCard rejected: {}", cardId);
    }

    private String generateCardNo() {
        StringBuilder sb = new StringBuilder("6225");
        SecureRandom random = new SecureRandom();
        for (int i = 0; i < 12; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    @Override
    public List<CreditCardVO> listByUser(Long userId) {
        List<CreditCard> cards = cardMapper.selectList(
            new LambdaQueryWrapper<CreditCard>()
                .eq(CreditCard::getUserId, userId)
                .eq(CreditCard::getDeleted, 0)
                .orderByDesc(CreditCard::getCreatedAt)
        );
        return cards.stream().map(this::toCardVO).collect(Collectors.toList());
    }

    @Override
    public CreditCardVO getById(Long userId, Long cardId) {
        CreditCard card = cardMapper.selectById(cardId);
        if (card == null || !card.getUserId().equals(userId)) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        return toCardVO(card);
    }

    @Override
    public List<CreditBillVO> getBills(Long userId, Long cardId) {
        CreditCard card = cardMapper.selectById(cardId);
        if (card == null || !card.getUserId().equals(userId)) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        List<CreditBill> bills = billMapper.selectList(
            new LambdaQueryWrapper<CreditBill>()
                .eq(CreditBill::getCardId, cardId)
                .eq(CreditBill::getDeleted, 0)
                .orderByDesc(CreditBill::getBillMonth)
        );
        return bills.stream().map(this::toBillVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void repay(Long userId, CreditRepayRequest request) {
        CreditBill bill = billMapper.selectForUpdate(request.getBillId());
        if (bill == null) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }

        CreditCard card = cardMapper.selectForUpdate(bill.getCardId());
        if (card == null || !card.getUserId().equals(userId)) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }

        if (bill.getStatus() != 2) {
            throw new BizException(ResultCode.BILL_STATUS_ERROR);
        }

        BigDecimal unpaid = bill.getBillAmount().subtract(bill.getPaidAmount());
        BigDecimal repayAmount = request.getAmount().min(unpaid);

        bill.setPaidAmount(bill.getPaidAmount().add(repayAmount));
        if (bill.getPaidAmount().compareTo(bill.getBillAmount()) >= 0) {
            bill.setStatus(3);
        }
        billMapper.updateById(bill);

        card.setAvailableLimit(card.getAvailableLimit().add(repayAmount));
        cardMapper.updateById(card);

        outboxRepository.save("CREDIT_CARD", card.getId().toString(), "CARD_REPAID", Map.of(
                "userId", userId,
                "cardId", card.getId(),
                "billId", bill.getId(),
                "amount", repayAmount
        ));
    }

    private CreditCardVO toCardVO(CreditCard card) {
        CreditCardVO vo = BeanUtil.copyProperties(card, CreditCardVO.class);
        vo.setCardNo(maskCardNo(card.getCardNo()));
        vo.setCardTypeName(CARD_TYPE_MAP.get(card.getCardType()));
        vo.setStatusName(STATUS_MAP.get(card.getStatus()));
        vo.setUsedLimit(card.getCreditLimit().subtract(card.getAvailableLimit()));
        return vo;
    }

    private String maskCardNo(String cardNo) {
        if (cardNo == null || cardNo.length() < 8) {
            return cardNo;
        }
        return cardNo.substring(0, 4) + "****" + cardNo.substring(cardNo.length() - 4);
    }

    private CreditBillVO toBillVO(CreditBill bill) {
        CreditBillVO vo = BeanUtil.copyProperties(bill, CreditBillVO.class);
        vo.setStatusName(BILL_STATUS_MAP.get(bill.getStatus()));
        vo.setUnpaidAmount(bill.getBillAmount().subtract(bill.getPaidAmount()));
        return vo;
    }
}
