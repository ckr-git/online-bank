package com.onlinebank.reporting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.reporting.entity.ReportSnapshot;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface ReportSnapshotMapper extends BaseMapper<ReportSnapshot> {

    @Insert("INSERT INTO t_report_snapshot(snapshot_type, biz_date, data, created_at) " +
            "VALUES(#{snapshotType}, #{bizDate}, CAST(#{data} AS JSONB), #{createdAt}) " +
            "ON CONFLICT (snapshot_type, biz_date) DO UPDATE SET " +
            "data = EXCLUDED.data, created_at = EXCLUDED.created_at")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertSnapshot(ReportSnapshot snapshot);
}
