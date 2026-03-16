package com.onlinebank.ledger.reconciliation.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.ledger.reconciliation.entity.ReconciliationDetail;
import com.onlinebank.ledger.reconciliation.entity.ReconciliationTask;

import java.time.LocalDate;
import java.util.List;

public interface ReconciliationService {
    ReconciliationTask runInternalRecon(LocalDate bizDate);
    Page<ReconciliationTask> getTaskList(int page, int size);
    ReconciliationTask getTask(Long taskId);
    List<ReconciliationDetail> getTaskDetails(Long taskId);
}
