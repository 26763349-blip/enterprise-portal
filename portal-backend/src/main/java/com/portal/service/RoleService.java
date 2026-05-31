package com.portal.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.portal.entity.Role;
import java.util.List;
import java.util.Map;

public interface RoleService {
    /** 分页查询角色 */
    Page<Role> page(int pageNum, int pageSize, String name);
    /** 获取所有角色（下拉选择） */
    List<Role> listAll();
    /** 根据ID获取角色 */
    Role getById(Long id);
    /** 新增角色 */
    void add(Role role, List<Long> permissionIds);
    /** 修改角色 */
    void update(Role role, List<Long> permissionIds);
    /** 删除角色 */
    void delete(Long id);
    /** 获取角色的权限ID列表 */
    List<Long> getPermissionIds(Long roleId);
}
