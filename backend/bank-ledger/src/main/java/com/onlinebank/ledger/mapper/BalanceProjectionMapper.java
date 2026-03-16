package com.onlinebank.ledger.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.ledger.entity.BalanceProjection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface BalanceProjectionMapper extends BaseMapper<BalanceProjection> {

    @Update("UPDATE t_balance_projection SET available_balance = available_balance + #{delta}, " +
            "version = version + 1, updated_at = CURRENT_TIMESTAMP " +
            "WHERE account_id = #{accountId} AND gl_account_id = #{glAccountId} AND version = #{expectedVersion}")
    int updateBalanceOptimistic(@Param("accountId") Long accountId,
                                @Param("glAccountId") Long glAccountId,
                                @Param("delta") BigDecimal delta,
                                @Param("expectedVersion") Long expectedVersion);

    @Select("SELECT * FROM t_balance_projection WHERE account_id = #{accountId}")
    List<BalanceProjection> findByAccountId(@Param("accountId") Long accountId);

    @Select("SELECT * FROM t_balance_projection WHERE account_id = #{accountId} AND gl_account_id = #{glAccountId} LIMIT 1")
    BalanceProjection findByAccountAndGl(@Param("accountId") Long accountId, @Param("glAccountId") Long glAccountId);

    @Insert("INSERT INTO t_balance_projection(account_id, gl_account_id, available_balance, frozen_balance, version, updated_at) " +
            "VALUES(#{accountId}, #{glAccountId}, 0, 0, 0, CURRENT_TIMESTAMP) " +
            "ON CONFLICT (account_id, gl_account_id) DO NOTHING")
    int initializeProjection(@Param("accountId") Long accountId, @Param("glAccountId") Long glAccountId);
}
