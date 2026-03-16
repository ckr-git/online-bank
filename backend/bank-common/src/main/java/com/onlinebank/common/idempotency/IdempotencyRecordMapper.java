package com.onlinebank.common.idempotency;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface IdempotencyRecordMapper extends BaseMapper<IdempotencyRecord> {

    @Insert("INSERT INTO t_idempotency_record(request_id, biz_type, user_id, expire_at, created_at) " +
            "VALUES(#{requestId}, #{bizType}, #{userId}, #{expireAt}, NOW()) " +
            "ON CONFLICT (request_id, biz_type) DO NOTHING")
    int insertIgnore(@Param("requestId") String requestId,
                     @Param("bizType") String bizType,
                     @Param("userId") Long userId,
                     @Param("expireAt") LocalDateTime expireAt);

    @Update("UPDATE t_idempotency_record SET result = #{result} " +
            "WHERE request_id = #{requestId} AND biz_type = #{bizType}")
    int updateResult(@Param("requestId") String requestId,
                     @Param("bizType") String bizType,
                     @Param("result") String result);

    @Delete("DELETE FROM t_idempotency_record WHERE expire_at <= CURRENT_TIMESTAMP")
    int deleteExpired();
}
