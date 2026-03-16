package com.onlinebank.ledger.reconciliation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.ledger.reconciliation.entity.ReconciliationDetail;
import com.onlinebank.ledger.reconciliation.entity.ReconciliationTask;
import com.onlinebank.ledger.reconciliation.mapper.AccountBalanceMapper;
import com.onlinebank.ledger.reconciliation.mapper.ReconciliationDetailMapper;
import com.onlinebank.ledger.reconciliation.mapper.ReconciliationTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReconciliationServiceImpl implements ReconciliationService {

    private final ReconciliationTaskMapper taskMapper;
    private final ReconciliationDetailMapper detailMapper;
    private final AccountBalanceMapper accountBalanceMapper;

    @Override
    @Transactional
    public ReconciliationTask runInternalRecon(LocalDate bizDate) {
        ReconciliationTask task = new ReconciliationTask();
        task.setReconType("INTERNAL");
        task.setBizDate(bizDate);
        task.setStatus("RUNNING");
        task.setTotalCount(0);
        task.setMatchCount(0);
        task.setDiffCount(0);
        task.setStartedAt(LocalDateTime.now());
        task.setCreatedAt(LocalDateTime.now());
        taskMapper.insertTask(task);

        int totalCount = 0;
        int matchCount = 0;
        int diffCount = 0;

        try {
            List<Map<String, Object>> accounts = accountBalanceMapper.findAllActiveAccounts();

            for (Map<String, Object> account : accounts) {
                totalCount++;
                Long accountId = ((Number) account.get("id")).longValue();
                String accountNo = (String) account.get("account_no");
                BigDecimal opBalance = account.get("balance") != null
                        ? new BigDecimal(account.get("balance").toString()) : BigDecimal.ZERO;

                BigDecimal ledgerBalance = accountBalanceMapper.getLedgerBalance(accountId);
                if (ledgerBalance == null) {
                    ledgerBalance = BigDecimal.ZERO;
                }

                BigDecimal diff = opBalance.subtract(ledgerBalance);

                if (diff.compareTo(BigDecimal.ZERO) != 0) {
                    diffCount++;
                    ReconciliationDetail detail = new ReconciliationDetail();
                    detail.setTaskId(task.getId());
                    detail.setAccountId(accountId);
                    detail.setAccountNo(accountNo);
                    detail.setOperationalBalance(opBalance);
                    detail.setLedgerBalance(ledgerBalance);
                    detail.setDiffAmount(diff);
                    detail.setStatus("DIFF");
                    detail.setCreatedAt(LocalDateTime.now());
                    detailMapper.insertDetail(detail);
                } else {
                    matchCount++;
                }
            }

            taskMapper.completeTask(task.getId(), "COMPLETED", totalCount, matchCount, diffCount,
                    LocalDateTime.now(), null);
            task.setStatus("COMPLETED");
            task.setTotalCount(totalCount);
            task.setMatchCount(matchCount);
            task.setDiffCount(diffCount);

            if (diffCount > 0) {
                log.warn("Reconciliation completed with {} differences out of {} accounts", diffCount, totalCount);
            } else {
                log.info("Reconciliation completed: all {} accounts balanced", totalCount);
            }
        } catch (Exception e) {
            taskMapper.completeTask(task.getId(), "FAILED", totalCount, matchCount, diffCount,
                    LocalDateTime.now(), e.getMessage());
            task.setStatus("FAILED");
            task.setErrorMsg(e.getMessage());
            log.error("Reconciliation failed for bizDate={}", bizDate, e);
        }

        return task;
    }

    @Override
    public Page<ReconciliationTask> getTaskList(int page, int size) {
        return taskMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<ReconciliationTask>()
                        .orderByDesc(ReconciliationTask::getCreatedAt));
    }

    @Override
    public ReconciliationTask getTask(Long taskId) {
        ReconciliationTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        return task;
    }

    @Override
    public List<ReconciliationDetail> getTaskDetails(Long taskId) {
        return detailMapper.selectList(
                new LambdaQueryWrapper<ReconciliationDetail>()
                        .eq(ReconciliationDetail::getTaskId, taskId)
                        .orderByAsc(ReconciliationDetail::getId));
    }
}
