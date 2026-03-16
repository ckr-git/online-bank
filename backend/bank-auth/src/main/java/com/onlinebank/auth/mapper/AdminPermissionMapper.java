package com.onlinebank.auth.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.auth.entity.AdminPermission;

@Mapper
public interface AdminPermissionMapper extends BaseMapper<AdminPermission> {
}
