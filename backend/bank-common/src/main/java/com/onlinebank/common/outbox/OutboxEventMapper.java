package com.onlinebank.common.outbox;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OutboxEventMapper extends BaseMapper<OutboxEvent> {

    @Select("SELECT * FROM t_outbox_event WHERE status = 0 AND next_retry_at <= NOW() ORDER BY created_at ASC LIMIT #{limit} FOR UPDATE SKIP LOCKED")
    List<OutboxEvent> findPendingEvents(int limit);

    @Update("UPDATE t_outbox_event SET status = 1, sent_at = NOW() WHERE id = #{id}")
    int markSent(Long id);

    @Update("UPDATE t_outbox_event SET retry_count = retry_count + 1, next_retry_at = NOW() + ((retry_count + 1) * INTERVAL '1 minute'), error_message = LEFT(#{errorMessage}, 512) WHERE id = #{id}")
    int markForRetry(Long id, String errorMessage);

    @Update("UPDATE t_outbox_event SET status = 2, error_message = #{errorMessage} WHERE id = #{id}")
    int markFailed(Long id, String errorMessage);
}
