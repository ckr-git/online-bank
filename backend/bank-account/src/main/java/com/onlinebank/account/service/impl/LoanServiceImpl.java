package com.onlinebank.account.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.dto.LoanApplyRequest;
import com.onlinebank.account.dto.LoanVO;
import com.onlinebank.account.dto.RepaymentPlanVO;
import com.onlinebank.account.entity.Loan;
import com.onlinebank.account.entity.RepaymentPlan;
import com.onlinebank.account.mapper.LoanMapper;
import com.onlinebank.account.mapper.RepaymentPlanMapper;
import com.onlinebank.account.client.RiskServiceClient;
import com.onlinebank.account.client.dto.RiskEvaluateRequest;
import com.onlinebank.account.client.dto.RiskEvaluateResponse;
import com.onlinebank.account.service.LoanService;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.outbox.OutboxRepository;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanMapper loanMapper;
    private final RepaymentPlanMapper repaymentPlanMapper;
    private final OutboxRepository outboxRepository;
    private final RiskServiceClient riskServiceClient;

    private static final Map<Integer, String> PRODUCT_TYPE_MAP = Map.of(
        1, "信用贷", 2, "房贷", 3, "车贷"
    );
    private static final Map<Integer, String> REPAYMENT_METHOD_MAP = Map.of(
        1, "等额本息", 2, "等额本金", 3, "先息后本"
    );
    private static final Map<Integer, String> STATUS_MAP = Map.of(
        1, "审核中", 2, "放款中", 3, "已结清", 4, "已拒绝"
    );
    private static final Map<Integer, String> PLAN_STATUS_MAP = Map.of(
        1, "待还", 2, "已还", 3, "逾期"
    );

    private static final Map<Integer, BigDecimal[]> RATE_RANGE = Map.of(
        1, new BigDecimal[]{new BigDecimal("0.045"), new BigDecimal("0.18")},
        2, new BigDecimal[]{new BigDecimal("0.035"), new BigDecimal("0.05")},
        3, new BigDecimal[]{new BigDecimal("0.04"), new BigDecimal("0.08")}
    );

    @Override
    @Transactional
    public Long apply(Long userId, LoanApplyRequest request) {
        BigDecimal[] rateRange = RATE_RANGE.get(request.getProductType());
        if (rateRange == null) {
            throw new BizException(ResultCode.PARAM_ERROR);
        }

        // Risk check before creating loan record
        RiskEvaluateRequest riskReq = new RiskEvaluateRequest();
        riskReq.setRequestId(UUID.randomUUID().toString());
        riskReq.setBizType("LOAN");
        riskReq.setUserId(userId);
        riskReq.setAmount(request.getAmount());
        Result<RiskEvaluateResponse> riskResult = riskServiceClient.evaluate(riskReq);
        RiskEvaluateResponse riskDecision = riskResult.getData();

        if ("REJECT".equals(riskDecision.getDecision())) {
            throw new BizException(ResultCode.LOAN_RISK_REJECTED);
        }

        BigDecimal rate = rateRange[0];

        Loan loan = new Loan();
        loan.setId(IdUtil.getSnowflakeNextId());
        loan.setUserId(userId);
        loan.setLoanNo(generateLoanNo());
        loan.setProductType(request.getProductType());
        loan.setAmount(request.getAmount());
        loan.setRate(rate);
        loan.setTerm(request.getTerm());
        loan.setRepaymentMethod(request.getRepaymentMethod());
        loan.setStatus(1);
        loan.setApplyDate(LocalDate.now());
        loanMapper.insert(loan);

        outboxRepository.save("LOAN", loan.getLoanNo(), "WORKFLOW_START_REQUEST", Map.of(
                "definitionName", "LOAN_APPROVAL",
                "bizType", "LOAN",
                "bizId", loan.getLoanNo(),
                "initiatorId", userId
        ));

        outboxRepository.save("LOAN", loan.getLoanNo(), "LOAN_SUBMITTED", Map.of(
                "userId", userId,
                "loanNo", loan.getLoanNo(),
                "amount", loan.getAmount(),
                "productType", loan.getProductType(),
                "rate", loan.getRate()
        ));

        return loan.getId();
    }

    @Override
    @Transactional
    public void onApproved(String loanNo) {
        Loan loan = loanMapper.selectOne(
                new LambdaQueryWrapper<Loan>().eq(Loan::getLoanNo, loanNo));
        if (loan == null) {
            log.warn("Loan not found for approval callback: {}", loanNo);
            return;
        }
        loan.setStatus(2);
        loan.setApproveDate(LocalDate.now());
        loanMapper.updateById(loan);

        generateRepaymentPlan(loan);

        outboxRepository.save("LOAN", loanNo, "LOAN_APPROVED", Map.of(
                "userId", loan.getUserId(),
                "loanNo", loanNo,
                "amount", loan.getAmount(),
                "rate", loan.getRate()
        ));
        log.info("Loan approved: {}", loanNo);
    }

    @Override
    @Transactional
    public void onRejected(String loanNo) {
        Loan loan = loanMapper.selectOne(
                new LambdaQueryWrapper<Loan>().eq(Loan::getLoanNo, loanNo));
        if (loan == null) return;
        loan.setStatus(4);
        loanMapper.updateById(loan);

        outboxRepository.save("LOAN", loanNo, "LOAN_REJECTED", Map.of(
                "userId", loan.getUserId(),
                "loanNo", loanNo
        ));
        log.info("Loan rejected: {}", loanNo);
    }

    private void generateRepaymentPlan(Loan loan) {
        long existCount = repaymentPlanMapper.selectCount(
                new LambdaQueryWrapper<RepaymentPlan>().eq(RepaymentPlan::getLoanId, loan.getId()));
        if (existCount > 0) return;

        BigDecimal monthlyRate = loan.getRate().divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);
        BigDecimal monthlyPayment = calcMonthlyPayment(loan);

        for (int i = 1; i <= loan.getTerm(); i++) {
            RepaymentPlan plan = new RepaymentPlan();
            plan.setId(IdUtil.getSnowflakeNextId());
            plan.setLoanId(loan.getId());
            plan.setPeriod(i);
            plan.setDueDate(loan.getApproveDate().plusMonths(i));
            plan.setTotalAmount(monthlyPayment);
            plan.setPrincipal(loan.getAmount().divide(new BigDecimal(loan.getTerm()), 2, RoundingMode.HALF_UP));
            plan.setInterest(monthlyPayment.subtract(plan.getPrincipal()));
            plan.setStatus(1);
            repaymentPlanMapper.insert(plan);
        }
    }

    private String generateLoanNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "LN" + date + IdUtil.getSnowflakeNextIdStr().substring(10);
    }

    @Override
    public List<LoanVO> listByUser(Long userId) {
        List<Loan> loans = loanMapper.selectList(
            new LambdaQueryWrapper<Loan>()
                .eq(Loan::getUserId, userId)
                .eq(Loan::getDeleted, 0)
                .orderByDesc(Loan::getCreatedAt)
        );
        return loans.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public LoanVO getById(Long userId, Long loanId) {
        Loan loan = loanMapper.selectById(loanId);
        if (loan == null || !loan.getUserId().equals(userId)) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        return toVO(loan);
    }

    @Override
    public List<RepaymentPlanVO> getRepaymentPlan(Long userId, Long loanId) {
        Loan loan = loanMapper.selectById(loanId);
        if (loan == null || !loan.getUserId().equals(userId)) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        List<RepaymentPlan> plans = repaymentPlanMapper.selectList(
            new LambdaQueryWrapper<RepaymentPlan>()
                .eq(RepaymentPlan::getLoanId, loanId)
                .eq(RepaymentPlan::getDeleted, 0)
                .orderByAsc(RepaymentPlan::getPeriod)
        );
        return plans.stream().map(this::toPlanVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void repay(Long userId, Long loanId, Long planId) {
        Loan loan = loanMapper.selectForUpdate(loanId);
        if (loan == null || !loan.getUserId().equals(userId)) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        if (loan.getStatus() != 2) {
            throw new BizException(ResultCode.LOAN_STATUS_ERROR);
        }

        RepaymentPlan plan = repaymentPlanMapper.selectForUpdate(planId);
        if (plan == null || !plan.getLoanId().equals(loanId)) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        if (plan.getStatus() != 1) {
            throw new BizException(ResultCode.PLAN_ALREADY_PAID);
        }

        plan.setStatus(2);
        plan.setPaidDate(LocalDate.now());
        repaymentPlanMapper.updateById(plan);

        long unpaidCount = repaymentPlanMapper.selectCount(
            new LambdaQueryWrapper<RepaymentPlan>()
                .eq(RepaymentPlan::getLoanId, loanId)
                .eq(RepaymentPlan::getStatus, 1)
        );
        if (unpaidCount == 0) {
            loan.setStatus(3);
            loanMapper.updateById(loan);
        }

        outboxRepository.save("LOAN", loan.getLoanNo(), "LOAN_REPAID", Map.of(
                "userId", userId,
                "loanNo", loan.getLoanNo(),
                "planId", planId,
                "period", plan.getPeriod(),
                "amount", plan.getTotalAmount()
        ));
    }

    private LoanVO toVO(Loan loan) {
        LoanVO vo = BeanUtil.copyProperties(loan, LoanVO.class);
        vo.setProductTypeName(PRODUCT_TYPE_MAP.get(loan.getProductType()));
        vo.setRepaymentMethodName(REPAYMENT_METHOD_MAP.get(loan.getRepaymentMethod()));
        vo.setStatusName(STATUS_MAP.get(loan.getStatus()));
        vo.setTotalInterest(calcTotalInterest(loan));
        vo.setMonthlyPayment(calcMonthlyPayment(loan));
        return vo;
    }

    private RepaymentPlanVO toPlanVO(RepaymentPlan plan) {
        RepaymentPlanVO vo = BeanUtil.copyProperties(plan, RepaymentPlanVO.class);
        vo.setStatusName(PLAN_STATUS_MAP.get(plan.getStatus()));
        return vo;
    }

    private BigDecimal calcTotalInterest(Loan loan) {
        BigDecimal monthlyRate = loan.getRate().divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);
        BigDecimal principal = loan.getAmount();
        int term = loan.getTerm();

        if (loan.getRepaymentMethod() == 1) {
            BigDecimal monthlyPayment = calcMonthlyPayment(loan);
            return monthlyPayment.multiply(new BigDecimal(term)).subtract(principal);
        } else if (loan.getRepaymentMethod() == 2) {
            BigDecimal totalInterest = BigDecimal.ZERO;
            BigDecimal monthlyPrincipal = principal.divide(new BigDecimal(term), 2, RoundingMode.HALF_UP);
            for (int i = 0; i < term; i++) {
                BigDecimal remaining = principal.subtract(monthlyPrincipal.multiply(new BigDecimal(i)));
                totalInterest = totalInterest.add(remaining.multiply(monthlyRate));
            }
            return totalInterest.setScale(2, RoundingMode.HALF_UP);
        } else {
            return principal.multiply(loan.getRate()).multiply(new BigDecimal(term))
                .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
        }
    }

    private BigDecimal calcMonthlyPayment(Loan loan) {
        BigDecimal monthlyRate = loan.getRate().divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);
        BigDecimal principal = loan.getAmount();
        int term = loan.getTerm();

        if (loan.getRepaymentMethod() == 1) {
            BigDecimal factor = monthlyRate.add(BigDecimal.ONE).pow(term);
            return principal.multiply(monthlyRate).multiply(factor)
                .divide(factor.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
        } else if (loan.getRepaymentMethod() == 2) {
            return principal.divide(new BigDecimal(term), 2, RoundingMode.HALF_UP)
                .add(principal.multiply(monthlyRate));
        } else {
            return principal.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
        }
    }
}
