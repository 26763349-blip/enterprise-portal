package com.portal.config;

import com.portal.entity.*;
import com.portal.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class DataInitializer {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final TodoMapper todoMapper;
    private final NoticeMapper noticeMapper;
    private final AppMapper appMapper;
    private final DeptMapper deptMapper;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public ApplicationRunner initData() {
        return args -> {
            // 检查是否已有数据
            Long userCount = userMapper.selectCount(new LambdaQueryWrapper<>());
            if (userCount != null && userCount > 0) {
                log.info("数据库已有 {} 条用户数据，跳过基础初始化", userCount);
                // 但仍检查是否需要补充系统管理权限菜单
                ensureSystemPermissions();
                return;
            }

            log.info("========== 开始初始化数据库 ==========");

            String encodedPwd = passwordEncoder.encode("admin123");
            log.info("密码 admin123 的 BCrypt 哈希: {}", encodedPwd);

            // 1. 部门
            log.info("初始化部门...");
            Dept dept1 = new Dept(); dept1.setName("总部"); dept1.setSort(1); deptMapper.insert(dept1);
            Dept dept2 = new Dept(); dept2.setName("技术部"); dept2.setParentId(dept1.getId()); dept2.setSort(1); deptMapper.insert(dept2);
            Dept dept3 = new Dept(); dept3.setName("产品部"); dept3.setParentId(dept1.getId()); dept3.setSort(2); deptMapper.insert(dept3);
            log.info("部门初始化完成: 总部(id={}), 技术部(id={}), 产品部(id={})", dept1.getId(), dept2.getId(), dept3.getId());

            // 2. 角色
            log.info("初始化角色...");
            Role adminRole = new Role(); adminRole.setCode("admin"); adminRole.setName("系统管理员"); adminRole.setStatus(1); roleMapper.insert(adminRole);
            Role userRole = new Role(); userRole.setCode("user"); userRole.setName("普通用户"); userRole.setStatus(1); roleMapper.insert(userRole);
            log.info("角色初始化完成: admin(id={}), user(id={})", adminRole.getId(), userRole.getId());

            // 3. 用户
            log.info("初始化用户...");
            User admin = new User(); admin.setUsername("admin"); admin.setName("系统管理员");
            admin.setPassword(encodedPwd); admin.setEmail("admin@portal.com");
            admin.setPhone("13800000000"); admin.setDeptId(dept1.getId()); admin.setStatus(1);
            userMapper.insert(admin);

            User zhangsan = new User(); zhangsan.setUsername("zhangsan"); zhangsan.setName("张三");
            zhangsan.setPassword(encodedPwd); zhangsan.setEmail("zhangsan@portal.com");
            zhangsan.setDeptId(dept2.getId()); zhangsan.setStatus(1);
            userMapper.insert(zhangsan);

            User lisi = new User(); lisi.setUsername("lisi"); lisi.setName("李四");
            lisi.setPassword(encodedPwd); lisi.setEmail("lisi@portal.com");
            lisi.setDeptId(dept3.getId()); lisi.setStatus(1);
            userMapper.insert(lisi);
            log.info("用户初始化完成: admin(id={}), zhangsan(id={}), lisi(id={})", admin.getId(), zhangsan.getId(), lisi.getId());

            // 4. 用户-角色关联
            log.info("初始化用户角色关联...");
            UserRole ur1 = new UserRole(); ur1.setUserId(admin.getId()); ur1.setRoleId(adminRole.getId());
            userRoleMapper.insert(ur1);
            UserRole ur2 = new UserRole(); ur2.setUserId(zhangsan.getId()); ur2.setRoleId(userRole.getId());
            userRoleMapper.insert(ur2);
            UserRole ur3 = new UserRole(); ur3.setUserId(lisi.getId()); ur3.setRoleId(userRole.getId());
            userRoleMapper.insert(ur3);
            log.info("用户角色关联完成");

            // 5. 权限菜单
            log.info("初始化权限菜单...");
            // 顶级菜单（父权限）
            Permission pm1 = new Permission(); pm1.setName("工作台"); pm1.setType("menu"); pm1.setPath("/dashboard"); pm1.setIcon("HomeFilled"); pm1.setSort(0); pm1.setStatus(1); permissionMapper.insert(pm1);
            Permission pm2 = new Permission(); pm2.setName("待办任务"); pm2.setType("menu"); pm2.setPath("/todo"); pm2.setIcon("List"); pm2.setSort(1); pm2.setStatus(1); permissionMapper.insert(pm2);
            Permission pm3 = new Permission(); pm3.setName("新闻通知"); pm3.setType("menu"); pm3.setPath("/notice"); pm3.setIcon("Bell"); pm3.setSort(2); pm3.setStatus(1); permissionMapper.insert(pm3);
            Permission pm4 = new Permission(); pm4.setName("应用广场"); pm4.setType("menu"); pm4.setPath("/apps"); pm4.setIcon("Grid"); pm4.setSort(3); pm4.setStatus(1); permissionMapper.insert(pm4);
            Permission pm5 = new Permission(); pm5.setName("个人中心"); pm5.setType("menu"); pm5.setPath("/profile"); pm5.setIcon("User"); pm5.setSort(4); pm5.setStatus(1); permissionMapper.insert(pm5);
            // 系统管理子菜单
            Permission psm = new Permission(); psm.setName("系统管理"); psm.setType("menu"); psm.setIcon("Setting"); psm.setSort(5); psm.setStatus(1); permissionMapper.insert(psm);
            Permission p6 = new Permission(); p6.setName("用户管理"); p6.setType("menu"); p6.setPath("/system/user"); p6.setIcon("UserFilled"); p6.setSort(1); p6.setParentId(psm.getId()); p6.setStatus(1); p6.setCode("system:user:list"); permissionMapper.insert(p6);
            Permission p7 = new Permission(); p7.setName("角色管理"); p7.setType("menu"); p7.setPath("/system/role"); p7.setIcon("Stamp"); p7.setSort(2); p7.setParentId(psm.getId()); p7.setStatus(1); p7.setCode("system:role:list"); permissionMapper.insert(p7);
            Permission p8 = new Permission(); p8.setName("权限管理"); p8.setType("menu"); p8.setPath("/system/permission"); p8.setIcon("Lock"); p8.setSort(3); p8.setParentId(psm.getId()); p8.setStatus(1); p8.setCode("system:permission:list"); permissionMapper.insert(p8);
            Permission p9 = new Permission(); p9.setName("组织架构"); p9.setType("menu"); p9.setPath("/system/org"); p9.setIcon("OfficeBuilding"); p9.setSort(4); p9.setParentId(psm.getId()); p9.setStatus(1); p9.setCode("system:org:list"); permissionMapper.insert(p9);
            log.info("权限菜单初始化完成");

            // 6. 角色-权限关联 (admin 拥有所有权限)
            log.info("初始化角色权限关联...");
            // admin 获得所有顶级菜单 + 系统管理子菜单
            Long[] allPermIds = { pm1.getId(), pm2.getId(), pm3.getId(), pm4.getId(), pm5.getId(), psm.getId(), p6.getId(), p7.getId(), p8.getId(), p9.getId() };
            for (Long pid : allPermIds) {
                RolePermission rp = new RolePermission();
                rp.setRoleId(adminRole.getId()); rp.setPermissionId(pid);
                rolePermissionMapper.insert(rp);
            }
            // 普通用户只有顶级菜单权限
            Long[] userPermIds = { pm1.getId(), pm2.getId(), pm3.getId(), pm4.getId(), pm5.getId() };
            for (Long pid : userPermIds) {
                RolePermission rp = new RolePermission();
                rp.setRoleId(userRole.getId()); rp.setPermissionId(pid);
                rolePermissionMapper.insert(rp);
            }
            log.info("角色权限关联完成");

            // 7. 待办任务 (根据实际 Todo 实体类字段)
            log.info("初始化待办任务...");
            Todo t1 = new Todo(); t1.setTitle("审批入职申请");
            t1.setApplicant("HR系统"); t1.setHandlerId(admin.getId()); t1.setPriority(3); // 3=特急
            t1.setStatus("pending"); t1.setDeadline(LocalDateTime.now().plusDays(1));
            todoMapper.insert(t1);

            Todo t2 = new Todo(); t2.setTitle("季度报告提交");
            t2.setApplicant("OA系统"); t2.setHandlerId(admin.getId()); t2.setPriority(2); // 2=紧急
            t2.setStatus("pending"); t2.setDeadline(LocalDateTime.now().plusDays(3));
            todoMapper.insert(t2);

            Todo t3 = new Todo(); t3.setTitle("代码评审");
            t3.setApplicant("GitLab"); t3.setHandlerId(zhangsan.getId()); t3.setPriority(3);
            t3.setStatus("pending"); t3.setDeadline(LocalDateTime.now().plusDays(1));
            todoMapper.insert(t3);
            log.info("待办任务初始化完成");

            // 8. 新闻通知 (根据实际 Notice 实体类字段)
            log.info("初始化新闻通知...");
            Notice n1 = new Notice(); n1.setTitle("公司2026年Q2季度会议通知");
            n1.setContent("请各部门负责人准时参加季度会议..."); n1.setType("announcement");
            n1.setAuthorId(admin.getId()); n1.setTop(true); n1.setStatus("published");
            n1.setScope("all");
            noticeMapper.insert(n1);

            Notice n2 = new Notice(); n2.setTitle("新员工入职培训安排");
            n2.setContent("本周三下午2点进行新员工入职培训..."); n2.setType("news");
            n2.setAuthorId(admin.getId()); n2.setStatus("published");
            n2.setScope("all");
            noticeMapper.insert(n2);
            log.info("新闻通知初始化完成");

            // 9. 应用 (根据实际 App 实体类字段)
            log.info("初始化应用...");
            App a1 = new App(); a1.setName("OA审批"); a1.setCode("oa");
            a1.setUrl("http://oa.example.com"); a1.setDescription("企业OA审批系统");
            a1.setCategory("work"); a1.setSort(1); a1.setStatus(1);
            appMapper.insert(a1);

            App a2 = new App(); a2.setName("HR系统"); a2.setCode("hr");
            a2.setUrl("http://hr.example.com"); a2.setDescription("人力资源管理系统");
            a2.setCategory("work"); a2.setSort(2); a2.setStatus(1);
            appMapper.insert(a2);
            log.info("应用初始化完成");

            log.info("========== 数据库初始化完成！ ==========");
        };
    }

    /**
     * 确保系统管理子菜单权限存在（用于增量升级场景）
     * 检查数据库中是否已有 system:user:list 等权限，如果没有则补插
     */
    private void ensureSystemPermissions() {
        // 检查是否已存在系统管理权限菜单
        Long count = permissionMapper.selectCount(
            new LambdaQueryWrapper<Permission>().eq(Permission::getCode, "system:user:list")
        );
        if (count != null && count > 0) {
            log.info("系统管理权限已存在，跳过补充");
            return;
        }

        log.info("检测到系统管理权限缺失，开始补充...");

        // 查找或创建"系统管理"父菜单
        Permission psm = permissionMapper.selectOne(
            new LambdaQueryWrapper<Permission>().eq(Permission::getName, "系统管理")
        );
        if (psm == null) {
            psm = new Permission();
            psm.setName("系统管理");
            psm.setType("menu");
            psm.setIcon("Setting");
            psm.setSort(5);
            psm.setStatus(1);
            permissionMapper.insert(psm);
            log.info("创建系统管理父菜单, id={}", psm.getId());
        }

        // 创建子菜单权限
        Permission p6 = new Permission(); p6.setName("用户管理"); p6.setType("menu"); p6.setPath("/system/user"); p6.setIcon("UserFilled"); p6.setSort(1); p6.setParentId(psm.getId()); p6.setStatus(1); p6.setCode("system:user:list"); permissionMapper.insert(p6);
        Permission p7 = new Permission(); p7.setName("角色管理"); p7.setType("menu"); p7.setPath("/system/role"); p7.setIcon("Stamp"); p7.setSort(2); p7.setParentId(psm.getId()); p7.setStatus(1); p7.setCode("system:role:list"); permissionMapper.insert(p7);
        Permission p8 = new Permission(); p8.setName("权限管理"); p8.setType("menu"); p8.setPath("/system/permission"); p8.setIcon("Lock"); p8.setSort(3); p8.setParentId(psm.getId()); p8.setStatus(1); p8.setCode("system:permission:list"); permissionMapper.insert(p8);
        Permission p9 = new Permission(); p9.setName("组织架构"); p9.setType("menu"); p9.setPath("/system/org"); p9.setIcon("OfficeBuilding"); p9.setSort(4); p9.setParentId(psm.getId()); p9.setStatus(1); p9.setCode("system:org:list"); permissionMapper.insert(p9);
        log.info("系统管理子菜单创建完成");

        // 找到 admin 角色，给它分配所有新权限
        Role adminRole = roleMapper.selectOne(
            new LambdaQueryWrapper<Role>().eq(Role::getCode, "admin")
        );
        if (adminRole != null) {
            Long[] newPermIds = { psm.getId(), p6.getId(), p7.getId(), p8.getId(), p9.getId() };
            for (Long pid : newPermIds) {
                // 检查是否已关联，避免重复
                Long existCount = rolePermissionMapper.selectCount(
                    new LambdaQueryWrapper<RolePermission>()
                        .eq(RolePermission::getRoleId, adminRole.getId())
                        .eq(RolePermission::getPermissionId, pid)
                );
                if (existCount == null || existCount == 0) {
                    RolePermission rp = new RolePermission();
                    rp.setRoleId(adminRole.getId());
                    rp.setPermissionId(pid);
                    rolePermissionMapper.insert(rp);
                }
            }
            log.info("admin 角色权限已补充");
        }

        log.info("系统管理权限补充完成！");
    }
}
