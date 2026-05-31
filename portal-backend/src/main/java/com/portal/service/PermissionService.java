package com.portal.service;

import com.portal.entity.Permission;
import java.util.List;

public interface PermissionService {
    /** 获取所有权限（树形） */
    List<Permission> getMenuTree();
    /** 根据ID获取权限 */
    Permission getById(Long id);
    /** 新增权限 */
    void add(Permission permission);
    /** 修改权限 */
    void update(Permission permission);
    /** 删除权限 */
    void delete(Long id);
}
