-- =====================================================
-- 企业内部门户系统 - H2 数据库初始化脚本
-- 注意：此 schema 必须与 Entity 类字段完全一致
-- =====================================================

-- ----------------------------
-- 1. 部门/组织表 (sys_dept)
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_dept (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id   BIGINT       DEFAULT 0,
    name        VARCHAR(100) NOT NULL,
    leader      VARCHAR(50)  DEFAULT NULL,
    sort        INT          DEFAULT 0,
    status      INT          DEFAULT 1,
    create_time TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    deleted     INT          DEFAULT 0
);

-- ----------------------------
-- 2. 用户表 (sys_user)
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    name        VARCHAR(50)  NOT NULL,
    password    VARCHAR(200) DEFAULT NULL,
    email       VARCHAR(100) DEFAULT NULL,
    phone       VARCHAR(20)  DEFAULT NULL,
    avatar      VARCHAR(500) DEFAULT NULL,
    dept_id     BIGINT       DEFAULT NULL,
    status      INT          DEFAULT 1,
    sso_uid     VARCHAR(100) DEFAULT NULL,
    create_time TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    deleted     INT          DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_dept_id ON sys_user (dept_id);
CREATE INDEX IF NOT EXISTS idx_username ON sys_user (username);

-- ----------------------------
-- 3. 角色表 (sys_role)
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_role (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(50)  NOT NULL UNIQUE,
    name        VARCHAR(100) NOT NULL,
    data_scope  VARCHAR(20)  DEFAULT 'self',
    sort        INT          DEFAULT 0,
    status      INT          DEFAULT 1,
    create_time TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    deleted     INT          DEFAULT 0
);

-- ----------------------------
-- 4. 权限/菜单表 (sys_permission)
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_permission (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id   BIGINT       DEFAULT 0,
    code        VARCHAR(100) DEFAULT NULL,
    name        VARCHAR(100) NOT NULL,
    type        VARCHAR(20)  NOT NULL,
    path        VARCHAR(200) DEFAULT NULL,
    icon        VARCHAR(100) DEFAULT NULL,
    sort        INT          DEFAULT 0,
    status      INT          DEFAULT 1,
    create_time TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------
-- 5. 用户-角色关联表 (sys_user_role)
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_user_role (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL
);

-- ----------------------------
-- 6. 角色-权限关联表 (sys_role_permission)
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL
);

-- ----------------------------
-- 7. 待办任务表 (portal_todo)
-- ----------------------------
CREATE TABLE IF NOT EXISTS portal_todo (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    source      VARCHAR(100) DEFAULT NULL,
    biz_id      VARCHAR(100) DEFAULT NULL,
    applicant   VARCHAR(100) DEFAULT NULL,
    handler_id  BIGINT       NOT NULL,
    deadline    TIMESTAMP    DEFAULT NULL,
    status      VARCHAR(20)  DEFAULT 'pending',
    priority    INT          DEFAULT 1,
    create_time TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------
-- 8. 新闻通知表 (portal_notice)
-- ----------------------------
CREATE TABLE IF NOT EXISTS portal_notice (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(200) NOT NULL,
    content        TEXT,
    type           VARCHAR(20)  DEFAULT 'announcement',
    author_id      BIGINT       DEFAULT NULL,
    top            BOOLEAN      DEFAULT FALSE,
    status         VARCHAR(20)  DEFAULT 'draft',
    scope          VARCHAR(20)  DEFAULT 'all',
    scope_dept_ids VARCHAR(500) DEFAULT NULL,
    create_time    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    update_time    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------
-- 9. 通知已读记录表 (portal_notice_read)
-- ----------------------------
CREATE TABLE IF NOT EXISTS portal_notice_read (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    notice_id  BIGINT NOT NULL,
    user_id    BIGINT NOT NULL,
    read_time  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(notice_id, user_id)
);

-- ----------------------------
-- 10. 应用注册表 (portal_app)
-- ----------------------------
CREATE TABLE IF NOT EXISTS portal_app (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    code        VARCHAR(50)  NOT NULL UNIQUE,
    url         VARCHAR(500) DEFAULT NULL,
    icon        VARCHAR(500) DEFAULT NULL,
    description VARCHAR(500) DEFAULT NULL,
    category    VARCHAR(50)  DEFAULT 'other',
    sort        INT          DEFAULT 0,
    status      INT          DEFAULT 1,
    create_time TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    deleted     INT          DEFAULT 0
);

-- ----------------------------
-- 11. 操作日志表 (sys_operation_log)
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       DEFAULT NULL,
    username    VARCHAR(50)  DEFAULT NULL,
    module      VARCHAR(100) DEFAULT NULL,
    operation   VARCHAR(100) DEFAULT NULL,
    method      VARCHAR(200) DEFAULT NULL,
    url         VARCHAR(500) DEFAULT NULL,
    ip          VARCHAR(50)  DEFAULT NULL,
    params      VARCHAR(2000) DEFAULT NULL,
    result      VARCHAR(2000) DEFAULT NULL,
    status      INT          DEFAULT NULL,
    cost_time   BIGINT       DEFAULT NULL,
    create_time TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);
