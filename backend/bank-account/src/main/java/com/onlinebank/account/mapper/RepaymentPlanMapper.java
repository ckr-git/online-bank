package com.onlinebank.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.account.entity.RepaymentPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RepaymentPlanMapper extends BaseMapper<RepaymentPlan> {

    @Select("SELECT * FROM t_repayment_plan WHERE id = #{id} FOR UPDATE")
    RepaymentPlan selectForUpdate(@Param("id") Long id);
}
