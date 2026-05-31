package com.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.portal.entity.Role;
import com.portal.entity.RolePermission;
import com.portal.entity.UserRole;
import com.portal.mapper.RoleMapper;
import com.portal.mapper.RolePermissionMapper;
import com.portal.mapper.UserRoleMapper;
import com.portal.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final UserRoleMapper userRoleMapper;

    @Override
    public Page<Role> page(int pageNum, int pageSize, String name) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Role::getName, name);
        }
        wrapper.orderByDesc(Role::getId);
        return roleMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public List<Role> listAll() {
        return roleMapper.selectList(
            new LambdaQueryWrapper<Role>().eq(Role::getStatus, 1).orderByAsc(Role::getSort)
        );
    }

    @Override
    public Role getById(Long id) {
        return roleMapper.selectById(id);
    }

    @Override
    @Transactional
    public void add(Role role, List<Long> permissionIds) {
        if (role.getStatus() == null) role.setStatus(1);
        if (role.getDataScope() == null) role.setDataScope("self");
        roleMapper.insert(role);
        savePermissions(role.getId(), permissionIds);
    }

    @Override
    @Transactional
    public void update(Role role, List<Long> permissionIds) {
        roleMapper.updateById(role);
        // 重新保存权限关联
        rolePermissionMapper.delete(
            new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, role.getId())
        );
        savePermissions(role.getId(), permissionIds);
    }

    private void savePermissions(Long roleId, List<Long> permissionIds) {
        if (permissionIds != null) {
            for (Long pid : permissionIds) {
                RolePermission rp = new RolePermission();
                rp.setRoleId(roleId);
                rp.setPermissionId(pid);
                rolePermissionMapper.insert(rp);
            }
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // 检查是否有用户关联
        Long count = userRoleMapper.selectCount(
            new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, id)
        );
        if (count != null && count > 0) {
            throw new RuntimeException("该角色已分配给用户，无法删除");
        }
        // 删除角色权限关联
        rolePermissionMapper.delete(
            new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, id)
        );
        roleMapper.deleteById(id);
    }

    @Override
    public List<Long> getPermissionIds(Long roleId) {
        List<RolePermission> list = rolePermissionMapper.selectList(
            new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId)
        );
        return list.stream().map(RolePermission::getPermissionId).toList();
    }
}
