package com.onlinebank.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.account.entity.CreditCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CreditCardMapper extends BaseMapper<CreditCard> {

    @Select("SELECT * FROM t_credit_card WHERE id = #{id} FOR UPDATE")
    CreditCard selectForUpdate(@Param("id") Long id);
}
