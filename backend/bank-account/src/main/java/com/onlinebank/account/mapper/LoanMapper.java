package com.onlinebank.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.account.entity.Loan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LoanMapper extends BaseMapper<Loan> {

    @Select("SELECT * FROM t_loan WHERE id = #{id} FOR UPDATE")
    Loan selectForUpdate(@Param("id") Long id);
}
