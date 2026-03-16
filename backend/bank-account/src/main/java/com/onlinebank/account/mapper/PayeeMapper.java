package com.onlinebank.account.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.account.entity.Payee;

@Mapper
public interface PayeeMapper extends BaseMapper<Payee> {
}
