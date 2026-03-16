package com.onlinebank.auth.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.auth.entity.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
