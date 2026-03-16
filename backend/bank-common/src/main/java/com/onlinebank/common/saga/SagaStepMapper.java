package com.onlinebank.common.saga;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SagaStepMapper extends BaseMapper<SagaStep> {

    @Insert("INSERT INTO t_saga_step(saga_instance_id, step_order, step_name, status, request_payload, created_at) " +
            "VALUES(#{sagaInstanceId}, #{stepOrder}, #{stepName}, #{status}, CAST(#{requestPayload} AS JSONB), #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertSagaStep(SagaStep step);

    @Select("SELECT id, saga_instance_id, step_order, step_name, status, request_payload::text AS request_payload, " +
            "response_payload::text AS response_payload, compensate_payload::text AS compensate_payload, " +
            "error_message, created_at, completed_at FROM t_saga_step WHERE saga_instance_id = #{sagaInstanceId} ORDER BY step_order ASC")
    List<SagaStep> findBySagaInstanceId(@Param("sagaInstanceId") Long sagaInstanceId);

    @Select("SELECT id, saga_instance_id, step_order, step_name, status, request_payload::text AS request_payload, " +
            "response_payload::text AS response_payload, compensate_payload::text AS compensate_payload, " +
            "error_message, created_at, completed_at FROM t_saga_step " +
            "WHERE saga_instance_id = #{sagaInstanceId} AND step_order = #{stepOrder} FOR UPDATE")
    SagaStep lockBySagaInstanceAndOrder(@Param("sagaInstanceId") Long sagaInstanceId, @Param("stepOrder") Integer stepOrder);

    @Select("SELECT id, saga_instance_id, step_order, step_name, status, request_payload::text AS request_payload, " +
            "response_payload::text AS response_payload, compensate_payload::text AS compensate_payload, " +
            "error_message, created_at, completed_at FROM t_saga_step " +
            "WHERE saga_instance_id = #{sagaInstanceId} AND status = 'COMPLETED' ORDER BY step_order DESC")
    List<SagaStep> findCompletedForCompensation(@Param("sagaInstanceId") Long sagaInstanceId);

    @Update("UPDATE t_saga_step SET status = 'EXECUTING' WHERE id = #{id}")
    int markExecuting(@Param("id") Long id);

    @Update("UPDATE t_saga_step SET status = 'COMPLETED', response_payload = CAST(#{responsePayload} AS JSONB), " +
            "compensate_payload = CAST(#{compensatePayload} AS JSONB), completed_at = #{completedAt} WHERE id = #{id}")
    int markCompleted(@Param("id") Long id,
                      @Param("responsePayload") String responsePayload,
                      @Param("compensatePayload") String compensatePayload,
                      @Param("completedAt") LocalDateTime completedAt);

    @Update("UPDATE t_saga_step SET status = 'FAILED', error_message = LEFT(#{errorMessage}, 1000), completed_at = #{completedAt} WHERE id = #{id}")
    int markFailed(@Param("id") Long id,
                   @Param("errorMessage") String errorMessage,
                   @Param("completedAt") LocalDateTime completedAt);

    @Update("UPDATE t_saga_step SET status = 'COMPENSATED', completed_at = #{completedAt} WHERE id = #{id}")
    int markCompensated(@Param("id") Long id, @Param("completedAt") LocalDateTime completedAt);
}
