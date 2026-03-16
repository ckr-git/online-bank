package com.onlinebank.ledger.reconciliation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.ledger.reconciliation.entity.ReconciliationTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;

@Mapper
public interface ReconciliationTaskMapper extends BaseMapper<ReconciliationTask> {

    @Insert("INSERT INTO t_reconciliation_task(recon_type, biz_date, status, total_count, match_count, diff_count, started_at, created_at) " +
            "VALUES(#{reconType}, #{bizDate}, #{status}, #{totalCount}, #{matchCount}, #{diffCount}, #{startedAt}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertTask(ReconciliationTask task);

    @Update("UPDATE t_reconciliation_task SET status = #{status}, total_count = #{totalCount}, match_count = #{matchCount}, " +
            "diff_count = #{diffCount}, finished_at = #{finishedAt}, error_msg = #{errorMsg} WHERE id = #{id}")
    int completeTask(@Param("id") Long id, @Param("status") String status,
                     @Param("totalCount") int totalCount, @Param("matchCount") int matchCount,
                     @Param("diffCount") int diffCount, @Param("finishedAt") LocalDateTime finishedAt,
                     @Param("errorMsg") String errorMsg);
}
