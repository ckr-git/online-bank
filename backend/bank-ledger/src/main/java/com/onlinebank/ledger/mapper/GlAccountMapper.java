package com.onlinebank.ledger.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.ledger.entity.GlAccount;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface GlAccountMapper extends BaseMapper<GlAccount> {
    @Select("SELECT * FROM t_gl_account WHERE account_code = #{code} AND deleted = 0 LIMIT 1")
    GlAccount findByCode(@Param("code") String code);
}
