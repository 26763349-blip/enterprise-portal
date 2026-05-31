-- =====================================================
-- 企业内部门户系统 - 数据库初始化脚本
-- 数据库: portal_db
-- =====================================================

CREATE DATABASE IF NOT EXISTS portal_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE portal_db;

-- ----------------------------
-- 1. 部门/组织表
-- ----------------------------
CREATE TABLE sys_dept (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id   BIGINT       DEFAULT 0       COMMENT '上级部门ID',
    name        VARCHAR(100) NOT NULL         COMMENT '部门名称',
    leader      VARCHAR(50)  DEFAULT NULL     COMMENT '负责人',
    sort        INT          DEFAULT 0        COMMENT '排序',
    status      TINYINT      DEFAULT 1        COMMENT '状态 0-禁用 1-启用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT      DEFAULT 0
) ENGINE=InnoDB COMMENT='部门表';

-- ----------------------------
-- 2. 用户表
-- ----------------------------
CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE   COMMENT '用户名/工号',
    name        VARCHAR(50)  NOT NULL         COMMENT '姓名',
    password    VARCHAR(200) DEFAULT NULL      COMMENT '密码(BCrypt)',
    email       VARCHAR(100) DEFAULT NULL      COMMENT '邮箱',
    phone       VARCHAR(20)  DEFAULT NULL      COMMENT '手机号',
    avatar      VARCHAR(500) DEFAULT NULL      COMMENT '头像',
    dept_id     BIGINT       DEFAULT NULL      COMMENT '部门ID',
    status      TINYINT      DEFAULT 1         COMMENT '状态 0-禁用 1-启用',
    sso_uid     VARCHAR(100) DEFAULT NULL      COMMENT 'SSO外部ID',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT      DEFAULT 0,
    INDEX idx_dept_id (dept_id),
    INDEX idx_username (username)
) ENGINE=InnoDB COMMENT='用户表';

-- ----------------------------
-- 3. 角色表
-- ----------------------------
CREATE TABLE sys_role (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(50)  NOT NULL UNIQUE   COMMENT '角色编码',
    name        VARCHAR(100) NOT NULL         COMMENT '角色名称',
    data_scope  VARCHAR(20)  DEFAULT 'self'    COMMENT '数据权限 self/dept/all',
    status      TINYINT      DEFAULT 1,
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT      DEFAULT 0
) ENGINE=InnoDB COMMENT='角色表';

-- ----------------------------
-- 4. 权限/菜单表
-- ----------------------------
CREATE TABLE sys_permission (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id   BIGINT       DEFAULT 0        COMMENT '父权限ID',
    code        VARCHAR(100) DEFAULT NULL      COMMENT '权限标识',
    name        VARCHAR(100) NOT NULL         COMMENT '名称',
    type        VARCHAR(20)  NOT NULL         COMMENT '类型 menu/button/api',
    path        VARCHAR(200) DEFAULT NULL      COMMENT '路由路径',
    icon        VARCHAR(100) DEFAULT NULL      COMMENT '图标',
    sort        INT          DEFAULT 0,
    status      TINYINT      DEFAULT 1,
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='权限/菜单表';

-- ----------------------------
-- 5. 用户-角色关联表
-- ----------------------------
CREATE TABLE sys_user_role (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB COMMENT='用户角色关联';

-- ----------------------------
-- 6. 角色-权限关联表
-- ----------------------------
CREATE TABLE sys_role_permission (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    UNIQUE KEY uk_role_perm (role_id, permission_id)
) ENGINE=InnoDB COMMENT='角色权限关联';

-- ----------------------------
-- 7. 待办事项表
-- ----------------------------
CREATE TABLE portal_todo (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL         COMMENT '标题',
    source      VARCHAR(50)  NOT NULL         COMMENT '来源系统',
    biz_id      VARCHAR(100) DEFAULT NULL      COMMENT '来源业务ID',
    applicant   VARCHAR(50)  DEFAULT NULL      COMMENT '发起人',
    handler_id  BIGINT       NOT NULL         COMMENT '处理人ID',
    deadline    DATETIME     DEFAULT NULL      COMMENT '截止时间',
    status      VARCHAR(20)  DEFAULT 'pending' COMMENT 'pending/done/cancelled',
    priority    INT          DEFAULT 1         COMMENT '1-普通 2-紧急 3-特急',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_handler_status (handler_id, status)
) ENGINE=InnoDB COMMENT='待办事项表';

-- ----------------------------
-- 8. 新闻/通知表
-- ----------------------------
CREATE TABLE portal_notice (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(200) NOT NULL       COMMENT '标题',
    content         TEXT                           COMMENT '内容(HTML)',
    type            VARCHAR(20)  NOT NULL       COMMENT 'announcement/news/system',
    author_id       BIGINT       NOT NULL       COMMENT '发布人ID',
    top             TINYINT      DEFAULT 0     COMMENT '是否置顶',
    status          VARCHAR(20)  DEFAULT 'draft' COMMENT 'draft/published',
    scope           VARCHAR(20)  DEFAULT 'all'  COMMENT 'all/dept',
    scope_dept_ids  VARCHAR(500) DEFAULT NULL   COMMENT '目标部门ID(逗号分隔)',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_type_status (type, status)
) ENGINE=InnoDB COMMENT='新闻通知表';

-- ----------------------------
-- 9. 通知已读记录表
-- ----------------------------
CREATE TABLE portal_notice_read (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    notice_id   BIGINT NOT NULL,
    user_id     BIGINT NOT NULL,
    read_time   DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_notice_user (notice_id, user_id)
) ENGINE=InnoDB COMMENT='通知已读记录';

-- ----------------------------
-- 10. 应用注册表
-- ----------------------------
CREATE TABLE portal_app (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL         COMMENT '应用名称',
    code        VARCHAR(50)  NOT NULL UNIQUE   COMMENT '应用编码',
    url         VARCHAR(500) NOT NULL         COMMENT '应用地址',
    icon        VARCHAR(500) DEFAULT NULL      COMMENT '应用图标',
    description VARCHAR(500) DEFAULT NULL      COMMENT '应用描述',
    category    VARCHAR(50)  DEFAULT 'default'  COMMENT '分类',
    sort        INT          DEFAULT 0        COMMENT '排序',
    status      TINYINT      DEFAULT 1        COMMENT '0-禁用 1-启用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT      DEFAULT 0
) ENGINE=InnoDB COMMENT='应用注册表';

-- ----------------------------
-- 11. 用户-部门关联表（兼职）
-- ----------------------------
CREATE TABLE sys_user_dept (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    dept_id BIGINT NOT NULL,
    is_primary TINYINT DEFAULT 0 COMMENT '是否主部门 0-否 1-是',
    position VARCHAR(50) DEFAULT NULL COMMENT '岗位',
    UNIQUE KEY uk_user_dept (user_id, dept_id)
) ENGINE=InnoDB COMMENT='用户部门关联（兼职）';

-- ----------------------------
-- 12. 操作日志表
-- ----------------------------
CREATE TABLE sys_operation_log (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       DEFAULT NULL      COMMENT '操作人ID',
    username    VARCHAR(50)  DEFAULT NULL      COMMENT '操作人',
    module      VARCHAR(50)  DEFAULT NULL      COMMENT '模块',
    operation   VARCHAR(200) NOT NULL         COMMENT '操作描述',
    method      VARCHAR(200) DEFAULT NULL      COMMENT '请求方法',
    url         VARCHAR(500) DEFAULT NULL      COMMENT '请求URL',
    ip          VARCHAR(50)  DEFAULT NULL      COMMENT 'IP地址',
    params      TEXT                           COMMENT '请求参数',
    result      TEXT                           COMMENT '返回结果',
    status      TINYINT      DEFAULT 1        COMMENT '0-失败 1-成功',
    cost_time   BIGINT       DEFAULT 0        COMMENT '耗时(ms)',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB COMMENT='操作日志表';

-- =====================================================
-- 初始化数据
-- =====================================================

-- 初始部门
INSERT INTO sys_dept (id, parent_id, name, leader) VALUES
(1, 0, '总公司', NULL),
(2, 1, '技术研发部', '李总'),
(3, 1, '人力资源部', '王芳'),
(4, 1, '财务管理部', '张明'),
(5, 2, '前端组', '刘洋'),
(6, 2, '后端组', '陈磊'),
(7, 2, '运维组', '赵强');

-- 初始角色
INSERT INTO sys_role (id, code, name, data_scope) VALUES
(1, 'admin', '系统管理员', 'all'),
(2, 'dept_admin', '部门管理员', 'dept'),
(3, 'user', '普通用户', 'self');

-- 初始菜单/权限
INSERT INTO sys_permission (id, parent_id, code, name, type, path, icon, sort) VALUES
(1,  0, 'dashboard',         '工作台',     'menu',   '/dashboard',         'HomeFilled',     1),
(2,  0, 'todo',              '待办任务',   'menu',   '/todo',              'List',           2),
(3,  0, 'notice',            '新闻通知',   'menu',   '/notice',            'Bell',           3),
(4,  0, 'apps',              '应用广场',   'menu',   '/apps',              'Grid',           4),
(5,  0, 'system',            '系统管理',   'menu',   '/system',            'Setting',        5),
(6,  5, 'system:user',       '用户管理',   'menu',   '/system/user',       'UserFilled',     1),
(7,  5, 'system:role',       '角色管理',   'menu',   '/system/role',       'Stamp',          2),
(8,  5, 'system:permission', '权限管理',   'menu',   '/system/permission', 'Lock',           3),
(9,  5, 'system:org',        '组织架构',   'menu',   '/system/org',        'OfficeBuilding', 4),
(10, 0, 'todo:handle',       '处理待办',   'button', NULL,                NULL,             0),
(11, 0, 'notice:publish',    '发布公告',   'button', NULL,                NULL,             0),
(12, 0, 'system:user:list',  '用户列表',   'api',    NULL,                NULL,             0),
(13, 0, 'system:user:create','创建用户',   'api',    NULL,                NULL,             0),
(14, 0, 'system:role:list',  '角色列表',   'api',    NULL,                NULL,             0),
(15, 0, 'system:org:list',   '组织架构',   'api',    NULL,                NULL,             0),
(16, 0, 'apps:manage',       '管理应用',   'api',    NULL,                NULL,             0);

-- 初始用户 (密码: admin123, BCrypt加密)
-- $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH
INSERT INTO sys_user (id, username, name, password, email, phone, dept_id) VALUES
(1, 'admin',  '系统管理员', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36VzuGzHbGvOaBgLrOxzGKq', 'admin@company.com', '13800000001', 1),
(2, 'zhangsan', '张三', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36VzuGzHbGvOaBgLrOxzGKq', 'zhangsan@company.com', '13800000002', 5),
(3, 'lisi', '李四', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36VzuGzHbGvOaBgLrOxzGKq', 'lisi@company.com', '13800000003', 6);

-- 管理员拥有所有权限
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1), (2, 3), (3, 3);
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- 初始应用
INSERT INTO portal_app (id, name, code, url, icon, description, category, sort) VALUES
(1, 'OA审批系统', 'oa', 'http://oa.company.com', 'https://img.icons8.com/fluency/48/approval.png', '办公自动化审批系统', 'office', 1),
(2, 'ERP系统', 'erp', 'http://erp.company.com', 'https://img.icons8.com/fluency/48/accounts-payable.png', '企业资源计划系统', 'business', 2),
(3, '项目管理系统', 'pm', 'http://pm.company.com', 'https://img.icons8.com/fluency/48/project-management.png', '项目进度与任务管理', 'business', 3),
(4, '知识库', 'wiki', 'http://wiki.company.com', 'https://img.icons8.com/fluency/48/knowledge.png', '企业知识管理平台', 'office', 4),
(5, 'CRM系统', 'crm', 'http://crm.company.com', 'https://img.icons8.com/fluency/48/customer-support.png', '客户关系管理系统', 'business', 5),
(6, '财务系统', 'finance', 'http://finance.company.com', 'https://img.icons8.com/fluency/48/money-bag.png', '财务报销与预算管理', 'business', 6);

-- 初始待办数据
INSERT INTO portal_todo (title, source, biz_id, applicant, handler_id, deadline, status, priority) VALUES
('请假审批 - 张三', 'OA', 'LEAVE-2026-001', '张三', 1, '2026-06-02 18:00:00', 'pending', 2),
('采购申请审批', 'ERP', 'PO-2026-015', '李四', 1, '2026-06-05 18:00:00', 'pending', 1),
('项目立项审批 - 新客户系统', 'PM', 'PJ-2026-008', '王芳', 1, '2026-06-10 18:00:00', 'pending', 3),
('合同签署确认', 'OA', 'CT-2026-022', '刘洋', 2, '2026-06-03 18:00:00', 'pending', 2),
('报销审批', 'FIN', 'EXP-2026-003', '赵强', 2, '2026-06-08 18:00:00', 'pending', 1),
('需求评审 - 用户中心改版', 'PM', 'REQ-2026-045', '陈磊', 3, '2026-06-04 18:00:00', 'pending', 1);

-- 初始公告
INSERT INTO portal_notice (title, content, type, author_id, top, status, scope) VALUES
('关于2026年端午节放假的通知', '<p>各部门：</p><p>根据国家法定节假日安排，2026年端午节放假时间为5月30日（周六）至6月1日（周一），共3天。请各部门提前做好工作安排。</p><p>祝大家节日快乐！</p>', 'announcement', 1, 1, 'published', 'all'),
('公司新办公区搬迁通知', '<p>公司将于2026年7月1日起搬迁至科技园区B座新办公区，请各部门配合做好搬迁工作。</p>', 'announcement', 1, 1, 'published', 'all'),
('技术研发部周报提交提醒', '<p>请技术部全体成员于每周五18:00前提交本周工作周报。</p>', 'news', 2, 0, 'published', 'dept'),
('系统升级维护公告', '<p>门户系统将于本周六凌晨2:00-6:00进行升级维护，届时系统将暂停服务。</p>', 'system', 1, 0, 'published', 'all');

-- 初始用户-部门关联
INSERT INTO sys_user_dept (user_id, dept_id, is_primary, position) VALUES
(1, 1, 1, '系统管理员'),
(2, 5, 1, '前端工程师'),
(3, 6, 1, '后端工程师');
