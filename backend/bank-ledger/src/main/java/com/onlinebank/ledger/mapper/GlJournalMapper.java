package com.onlinebank.ledger.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.ledger.entity.GlJournal;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface GlJournalMapper extends BaseMapper<GlJournal> {
    @Select("SELECT * FROM t_gl_journal WHERE event_id = #{eventId} LIMIT 1")
    GlJournal findByEventId(@Param("eventId") String eventId);

    @Insert("INSERT INTO t_gl_journal(journal_no, event_id, biz_type, biz_id, post_date, memo, status, created_by, created_at) " +
            "VALUES(#{journalNo}, #{eventId}, #{bizType}, #{bizId}, #{postDate}, #{memo}, #{status}, #{createdBy}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertJournal(GlJournal journal);
}
