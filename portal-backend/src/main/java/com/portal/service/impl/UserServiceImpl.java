package com.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.portal.entity.*;
import com.portal.mapper.*;
import com.portal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final DeptMapper deptMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User getByUsername(String username) {
        return userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
    }

    @Override
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public Map<String, Object> getCurrentUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) return null;

        List<String> roles = roleMapper.selectByUserId(userId).stream()
                .map(Role::getCode)
                .collect(Collectors.toList());

        String deptName = null;
        if (user.getDeptId() != null) {
            Dept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) deptName = dept.getName();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("name", user.getName());
        data.put("email", user.getEmail());
        data.put("phone", user.getPhone());
        data.put("avatar", user.getAvatar());
        data.put("deptId", user.getDeptId());
        data.put("deptName", deptName);
        data.put("roles", roles);
        data.put("status", user.getStatus());
        return data;
    }

    @Override
    public Map<String, Object> getUserMenus(Long userId) {
        List<Permission> permissions = permissionMapper.selectByUserId(userId);

        List<Map<String, Object>> menus = permissions.stream()
                .filter(p -> "menu".equals(p.getType()))
                .map(p -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", p.getId());
                    m.put("path", p.getPath());
                    m.put("name", p.getName());
                    m.put("icon", p.getIcon());
                    m.put("parentId", p.getParentId());
                    m.put("sort", p.getSort());
                    return m;
                })
                .collect(Collectors.toList());

        // 收集所有有 code 的权限（包括菜单类型），用于前端权限判断
        List<String> permCodes = permissions.stream()
                .map(Permission::getCode)
                .filter(Objects::nonNull)
                .filter(c -> !c.isEmpty())
                .collect(Collectors.toList());

        Map<String, Object> data = new HashMap<>();
        data.put("menus", menus);
        data.put("permissions", permCodes);
        return data;
    }

    @Override
    public boolean verifyPassword(String rawPassword, String encodedPassword) {
        if (encodedPassword == null) return false;
        // 兼容开发模式：数据库里是明文密码
        boolean isBcrypt = encodedPassword.startsWith("$2a$")
                || encodedPassword.startsWith("$2b$")
                || encodedPassword.startsWith("$2y$");
        if (!isBcrypt) {
            return rawPassword.equals(encodedPassword);
        }
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    public void upgradePassword(Long userId, String rawPassword) {
        User user = new User();
        user.setId(userId);
        user.setPassword(passwordEncoder.encode(rawPassword));
        userMapper.updateById(user);
    }

    // ====== 管理接口 ======

    @Override
    public Page<User> page(int pageNum, int pageSize, String username, String name, Integer status, Long deptId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) wrapper.like(User::getUsername, username);
        if (StringUtils.hasText(name)) wrapper.like(User::getName, name);
        if (status != null) wrapper.eq(User::getStatus, status);
        if (deptId != null) wrapper.eq(User::getDeptId, deptId);
        wrapper.orderByDesc(User::getId);
        return userMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    @Transactional
    public void add(User user, List<Long> roleIds) {
        // 检查用户名是否已存在
        Long count = userMapper.selectCount(
            new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername())
        );
        if (count != null && count > 0) {
            throw new RuntimeException("用户名已存在");
        }
        // 设置默认密码
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode("123456"));
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        if (user.getStatus() == null) user.setStatus(1);
        userMapper.insert(user);
        saveRoles(user.getId(), roleIds);
    }

    @Override
    @Transactional
    public void update(User user, List<Long> roleIds) {
        // 不允许修改用户名
        User existing = userMapper.selectById(user.getId());
        if (existing == null) throw new RuntimeException("用户不存在");
        if (user.getUsername() != null && !user.getUsername().equals(existing.getUsername())) {
            // 检查新用户名是否冲突
            Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername())
            );
            if (count != null && count > 0) throw new RuntimeException("用户名已存在");
        }
        // 清除密码字段，避免覆盖
        user.setPassword(null);
        userMapper.updateById(user);
        if (roleIds != null) {
            userRoleMapper.delete(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getId())
            );
            saveRoles(user.getId(), roleIds);
        }
    }

    private void saveRoles(Long userId, List<Long> roleIds) {
        if (roleIds != null) {
            for (Long rid : roleIds) {
                UserRole ur = new UserRole();
                ur.setUserId(userId);
                ur.setRoleId(rid);
                userRoleMapper.insert(ur);
            }
        }
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public void resetPassword(Long id) {
        User user = new User();
        user.setId(id);
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
    }

    @Override
    public void delete(Long id) {
        // 删除用户角色关联
        userRoleMapper.delete(
            new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, id)
        );
        userMapper.deleteById(id);
    }

    @Override
    public List<Long> getRoleIds(Long userId) {
        List<UserRole> list = userRoleMapper.selectList(
            new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        );
        return list.stream().map(UserRole::getRoleId).toList();
    }
}
