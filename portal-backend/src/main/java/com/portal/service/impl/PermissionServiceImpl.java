package com.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.portal.entity.Permission;
import com.portal.entity.RolePermission;
import com.portal.mapper.PermissionMapper;
import com.portal.mapper.RolePermissionMapper;
import com.portal.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;

    @Override
    public List<Permission> getMenuTree() {
        return permissionMapper.selectList(
            new LambdaQueryWrapper<Permission>().orderByAsc(Permission::getSort, Permission::getId)
        );
    }

    @Override
    public Permission getById(Long id) {
        return permissionMapper.selectById(id);
    }

    @Override
    public void add(Permission permission) {
        if (permission.getParentId() == null) permission.setParentId(0L);
        if (permission.getStatus() == null) permission.setStatus(1);
        if (permission.getSort() == null) permission.setSort(0);
        permissionMapper.insert(permission);
    }

    @Override
    public void update(Permission permission) {
        permissionMapper.updateById(permission);
    }

    @Override
    public void delete(Long id) {
        // 检查是否有子权限
        Long childCount = permissionMapper.selectCount(
            new LambdaQueryWrapper<Permission>().eq(Permission::getParentId, id)
        );
        if (childCount != null && childCount > 0) {
            throw new RuntimeException("该权限下有子权限，无法删除");
        }
        // 检查是否被角色引用
        Long refCount = rolePermissionMapper.selectCount(
            new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getPermissionId, id)
        );
        if (refCount != null && refCount > 0) {
            throw new RuntimeException("该权限已分配给角色，无法删除");
        }
        permissionMapper.deleteById(id);
    }
}
