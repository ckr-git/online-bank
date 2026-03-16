package com.onlinebank.reporting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.reporting.entity.ReportJob;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;

@Mapper
public interface ReportJobMapper extends BaseMapper<ReportJob> {

    @Insert("INSERT INTO t_report_job(report_type, params, status, created_by, created_at) " +
            "VALUES(#{reportType}, CAST(#{params} AS JSONB), #{status}, #{createdBy}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertJob(ReportJob job);

    @Select("SELECT * FROM t_report_job WHERE id = #{id}")
    ReportJob selectJobById(@Param("id") Long id);

    @Update("UPDATE t_report_job SET status = #{status}, file_path = #{filePath}, " +
            "error_message = #{errorMessage}, completed_at = #{completedAt} WHERE id = #{id}")
    int updateJobStatus(@Param("id") Long id,
                        @Param("status") String status,
                        @Param("filePath") String filePath,
                        @Param("errorMessage") String errorMessage,
                        @Param("completedAt") LocalDateTime completedAt);
}
