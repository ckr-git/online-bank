package com.onlinebank.account.job;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.entity.CreditBill;
import com.onlinebank.account.entity.CreditCard;
import com.onlinebank.account.entity.JobExecutionLog;
import com.onlinebank.account.entity.Transaction;
import com.onlinebank.account.mapper.CreditBillMapper;
import com.onlinebank.account.mapper.CreditCardMapper;
import com.onlinebank.account.mapper.TransactionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreditBillGenerationJob extends AbstractScheduledJob {

    private final CreditCardMapper creditCardMapper;
    private final CreditBillMapper creditBillMapper;
    private final TransactionMapper transactionMapper;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(cron = "0 5 0 * * ?")
    @SchedulerLock(name = "creditBillGeneration", lockAtMostFor = "PT30M", lockAtLeastFor = "PT1M")
    public void execute() {
        JobExecutionLog logEntry = startLog("creditBillGeneration");
        try {
            int today = LocalDate.now().getDayOfMonth();
            String currentMonth = YearMonth.now().toString();
            int processed = 0;

            List<CreditCard> cards = creditCardMapper.selectList(
                    new LambdaQueryWrapper<CreditCard>()
                            .eq(CreditCard::getBillDay, today)
                            .eq(CreditCard::getStatus, 2));

            for (CreditCard card : cards) {
                boolean exists = creditBillMapper.selectCount(
                        new LambdaQueryWrapper<CreditBill>()
                                .eq(CreditBill::getCardId, card.getId())
                                .eq(CreditBill::getBillMonth, currentMonth)) > 0;
                if (exists) continue;

                try {
                    transactionTemplate.executeWithoutResult(tx -> {
                        BigDecimal consumption = calculateConsumption(card.getId());

                        CreditBill bill = new CreditBill();
                        bill.setId(IdUtil.getSnowflakeNextId());
                        bill.setCardId(card.getId());
                        bill.setBillMonth(currentMonth);
                        bill.setBillAmount(consumption);
                        bill.setMinPayment(consumption.multiply(new BigDecimal("0.1"))
                                .max(new BigDecimal("10")).setScale(2, RoundingMode.HALF_UP));
                        bill.setPaidAmount(BigDecimal.ZERO);
                        bill.setDueDate(LocalDate.now().plusDays(
                                Math.max(card.getDueDay() - card.getBillDay(), 0) + (card.getDueDay() < card.getBillDay() ? 30 : 0)));
                        bill.setStatus(2);
                        bill.setDeleted(0);
                        creditBillMapper.insert(bill);
                    });
                    processed++;
                } catch (Exception e) {
                    log.error("Failed to generate bill for card {}: {}", card.getId(), e.getMessage());
                }
            }
            completeLog(logEntry, processed);
        } catch (Exception e) {
            failLog(logEntry, e.getMessage());
        }
    }

    private BigDecimal calculateConsumption(Long cardId) {
        List<Transaction> transactions = transactionMapper.selectList(
                new LambdaQueryWrapper<Transaction>()
                        .eq(Transaction::getFromAccount, cardId.toString())
                        .eq(Transaction::getTxType, 5));
        return transactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
