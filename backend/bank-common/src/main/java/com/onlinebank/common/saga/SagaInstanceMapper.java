package com.onlinebank.common.saga;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

@Mapper
public interface SagaInstanceMapper extends BaseMapper<SagaInstance> {

    @Insert("INSERT INTO t_saga_instance(saga_type, biz_id, status, current_step, total_steps, payload, created_at, updated_at) " +
            "VALUES(#{sagaType}, #{bizId}, #{status}, #{currentStep}, #{totalSteps}, CAST(#{payload} AS JSONB), #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertSagaInstance(SagaInstance instance);

    @Select("SELECT id, saga_type, biz_id, status, current_step, total_steps, payload::text AS payload, created_at, updated_at " +
            "FROM t_saga_instance WHERE id = #{id} FOR UPDATE")
    SagaInstance lockById(@Param("id") Long id);

    @Update("UPDATE t_saga_instance SET status = #{status}, current_step = #{currentStep}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateProgress(@Param("id") Long id,
                       @Param("status") String status,
                       @Param("currentStep") Integer currentStep,
                       @Param("updatedAt") java.time.LocalDateTime updatedAt);
}
