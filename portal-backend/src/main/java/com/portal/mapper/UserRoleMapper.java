package com.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.portal.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户-角色关联 Mapper
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {
}
