package com.onlinebank.reporting.mapper;

import com.onlinebank.reporting.dto.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface ReportMapper {

    @Select("SELECT " +
            "COALESCE((SELECT COUNT(1) FROM t_workflow_task WHERE status = 0), 0) AS pending_approvals, " +
            "COALESCE((SELECT COUNT(1) FROM t_transaction WHERE DATE(created_at) = CURRENT_DATE), 0) AS today_tx_count, " +
            "COALESCE((SELECT SUM(amount) FROM t_transaction WHERE DATE(created_at) = CURRENT_DATE AND status = 2), 0) AS today_tx_amount, " +
            "COALESCE((SELECT COUNT(1) FROM t_account WHERE DATE(created_at) = CURRENT_DATE), 0) AS today_new_accounts, " +
            "COALESCE((SELECT COUNT(1) FROM t_repayment_plan WHERE status = 3), 0) AS overdue_count")
    DashboardStatsVO getDashboardStats();

    @Select("SELECT TO_CHAR(DATE(created_at), 'YYYY-MM-DD') AS date, COUNT(1) AS count, " +
            "COALESCE(SUM(amount), 0) AS total_amount " +
            "FROM t_transaction WHERE created_at >= #{startDate} " +
            "GROUP BY DATE(created_at) ORDER BY DATE(created_at)")
    List<TrendPointVO> getTransactionTrend(@Param("startDate") LocalDate startDate);

    @Select("SELECT TO_CHAR(DATE(created_at), 'YYYY-MM-DD') AS date, COUNT(1) AS new_accounts " +
            "FROM t_account WHERE created_at >= #{startDate} " +
            "GROUP BY DATE(created_at) ORDER BY DATE(created_at)")
    List<TrendPointVO> getAccountGrowth(@Param("startDate") LocalDate startDate);

    @Select("SELECT " +
            "COALESCE((SELECT COUNT(1) FROM t_repayment_plan WHERE status = 3), 0) AS total_overdue, " +
            "COALESCE((SELECT SUM(total_amount) FROM t_repayment_plan WHERE status = 3), 0) AS overdue_amount, " +
            "CASE WHEN COALESCE((SELECT COUNT(1) FROM t_repayment_plan), 0) = 0 THEN 0 " +
            "ELSE ROUND(COALESCE((SELECT COUNT(1) FROM t_repayment_plan WHERE status = 3), 0)::numeric / " +
            "COALESCE((SELECT COUNT(1) FROM t_repayment_plan), 1) * 100, 2) END AS overdue_rate")
    OverdueStatsVO getOverdueStats();

    @Select("SELECT p.product_name AS product_name, COALESCE(SUM(h.amount), 0) AS total_amount, " +
            "COUNT(DISTINCT h.user_id) AS holder_count " +
            "FROM t_finance_holding h JOIN t_finance_product p ON h.product_id = p.id " +
            "GROUP BY p.product_name ORDER BY total_amount DESC")
    List<ProductRankVO> getProductRanking();

    @Select("SELECT id AS account_id, user_id, account_no, account_type, balance, status " +
            "FROM t_account ORDER BY id")
    List<Map<String, Object>> getDailyBalanceSnapshot();

    @Select("SELECT TO_CHAR(#{bizDate}, 'YYYY-MM-DD') AS biz_date, " +
            "COALESCE(COUNT(1), 0) AS tx_count, COALESCE(SUM(amount), 0) AS total_amount, " +
            "COALESCE(SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END), 0) AS success_count, " +
            "COALESCE(SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END), 0) AS failed_count " +
            "FROM t_transaction WHERE DATE(created_at) = #{bizDate}")
    Map<String, Object> getTransactionSummary(@Param("bizDate") LocalDate bizDate);
}
