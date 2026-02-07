package com.onlinebank.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.account.entity.FinanceHolding;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FinanceHoldingMapper extends BaseMapper<FinanceHolding> {

    @Select("SELECT * FROM t_finance_holding WHERE id = #{id} FOR UPDATE")
    FinanceHolding selectForUpdate(@Param("id") Long id);
}
