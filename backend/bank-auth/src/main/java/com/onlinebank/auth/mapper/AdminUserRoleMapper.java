package com.onlinebank.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.auth.entity.AdminUserRole;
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
import java.util.List;

@Mapper
public interface AdminUserRoleMapper extends BaseMapper<AdminUserRole> {

    @Select("SELECT r.role_code FROM t_admin_user_role ur " +
            "JOIN t_admin_role r ON ur.role_id = r.id " +
            "WHERE ur.user_id = #{userId} AND r.deleted = 0 AND r.status = 1")
    List<String> findRoleCodesByUserId(@Param("userId") Long userId);
}
