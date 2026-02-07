package com.onlinebank.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.account.entity.Deposit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DepositMapper extends BaseMapper<Deposit> {

    @Select("SELECT * FROM t_deposit WHERE id = #{id} FOR UPDATE")
    Deposit selectForUpdate(@Param("id") Long id);
}
