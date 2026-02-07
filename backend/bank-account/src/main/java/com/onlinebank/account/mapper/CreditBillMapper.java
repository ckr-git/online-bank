package com.onlinebank.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.account.entity.CreditBill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CreditBillMapper extends BaseMapper<CreditBill> {

    @Select("SELECT * FROM t_credit_bill WHERE id = #{id} FOR UPDATE")
    CreditBill selectForUpdate(@Param("id") Long id);
}
