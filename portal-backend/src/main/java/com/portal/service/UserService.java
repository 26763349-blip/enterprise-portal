package com.portal.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.portal.entity.Permission;
import com.portal.entity.User;
import java.util.List;
import java.util.Map;

public interface UserService {
    User getByUsername(String username);
    User getById(Long id);
    Map<String, Object> getCurrentUserInfo(Long userId);
    Map<String, Object> getUserMenus(Long userId);
    boolean verifyPassword(String rawPassword, String encodedPassword);

    /** 升级明文密码为 BCrypt 哈希 */
    void upgradePassword(Long userId, String rawPassword);

    /** ====== 管理接口 ====== */

    /** 分页查询用户 */
    Page<User> page(int pageNum, int pageSize, String username, String name, Integer status, Long deptId);
    /** 新增用户 */
    void add(User user, List<Long> roleIds);
    /** 修改用户 */
    void update(User user, List<Long> roleIds);
    /** 修改用户状态（启用/禁用） */
    void updateStatus(Long id, Integer status);
    /** 重置密码 */
    void resetPassword(Long id);
    /** 删除用户 */
    void delete(Long id);
    /** 获取用户的角色ID列表 */
    List<Long> getRoleIds(Long userId);
}
