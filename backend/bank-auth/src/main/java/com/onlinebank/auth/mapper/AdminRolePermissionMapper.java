package com.onlinebank.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.auth.entity.AdminRolePermission;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface AdminRolePermissionMapper extends BaseMapper<AdminRolePermission> {

    @Select("SELECT DISTINCT p.perm_code FROM t_admin_role_permission rp " +
            "JOIN t_admin_permission p ON rp.permission_id = p.id " +
            "JOIN t_admin_user_role ur ON ur.role_id = rp.role_id " +
            "JOIN t_admin_role r ON ur.role_id = r.id " +
            "WHERE ur.user_id = #{userId} AND p.deleted = 0 " +
            "AND r.deleted = 0 AND r.status = 1 " +
            "ORDER BY p.perm_code")
    List<String> findPermCodesByUserId(@Param("userId") Long userId);
}
