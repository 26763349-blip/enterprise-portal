# 企业内部门户系统 - 启动指南

## 一、前端启动 (portal-frontend)

```bash
cd portal-frontend

# 1. 安装依赖
npm install

# 2. 启动开发服务器
npm run dev
# 访问 http://localhost:3000

# 3. 构建生产版本
npm run build
```

### 前端技术栈
- Vue 3 + Vite 6
- Element Plus 2.x（UI 组件库）
- Pinia（状态管理）
- Vue Router 4（路由 + 权限守卫）
- Axios（HTTP 请求 + 拦截器）

### 前端项目结构
```
src/
├── api/            # API 接口定义
├── composables/    # 组合式函数（权限指令等）
├── layout/         # 主布局（侧边栏 + 顶栏 + 内容区）
├── router/         # 路由配置 + 全局守卫
├── stores/         # Pinia 状态管理（用户、权限）
├── styles/         # 全局样式
├── utils/          # 工具函数（request 封装）
└── views/          # 页面组件
    ├── login/      # 登录页 + SSO 回调页
    ├── dashboard/  # 工作台首页
    ├── todo/       # 待办任务
    ├── notice/     # 新闻通知
    ├── apps/       # 应用广场
    └── profile/    # 个人中心
```

---

## 二、后端启动 (portal-backend)

```bash
cd portal-backend

# 1. 创建数据库（执行 schema.sql）
mysql -u root -p < src/main/resources/schema.sql

# 2. 修改数据库连接配置
#    编辑 src/main/resources/application.yml
#    设置 spring.datasource.username/password

# 3. 编译并启动
mvn spring-boot:run
# 或
mvn clean package -DskipTests
java -jar target/enterprise-portal-1.0.0.jar

# 4. 访问接口文档
# http://localhost:8080/doc.html
```

### 后端技术栈
- Spring Boot 3.3 + Java 17
- Spring Security + JWT 认证
- MyBatis Plus（ORM）
- MySQL 8 + Redis
- Knife4j / Swagger（接口文档）
- Lombok + Hutool

### 后端项目结构
```
src/main/java/com/portal/
├── config/         # Security、MyBatisPlus、CORS 配置
├── controller/     # REST 接口（认证、待办、通知）
├── dto/            # 统一响应体 Result
├── entity/         # 数据库实体
├── exception/      # 全局异常处理
├── mapper/         # MyBatis Mapper
├── security/       # JWT 工具 + 认证过滤器
└── PortalApplication.java
```

---

## 三、默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin  | admin123 | 系统管理员（全部权限）|
| zhangsan | admin123 | 普通用户 |
| lisi   | admin123 | 普通用户 |

---

## 四、核心功能清单

### 已实现脚手架
- [x] 登录页（账号密码 + SSO 入口）
- [x] SSO 回调处理页
- [x] 路由守卫 + 按钮级权限控制
- [x] 主布局（可折叠侧边栏 + 顶栏 + 面包屑）
- [x] 工作台首页（欢迎区 + 快捷入口 + 待办/公告双栏）
- [x] 待办任务页（列表 + 筛选 + 分页）
- [x] 新闻通知页（分类 Tab + 已读未读）
- [x] 应用广场页（搜索 + 卡片展示）
- [x] 个人中心（信息 + 角色 + 操作记录 + 偏好设置）
- [x] JWT 认证 + Spring Security 配置
- [x] 统一异常处理 + 统一响应格式
- [x] 数据库建表脚本（9 张核心表 + 初始数据）

### 待后续开发
- [ ] 组织架构树形组件
- [ ] RBAC 权限管理界面
- [ ] 工作流引擎集成（Flowable）
- [ ] WebSocket 实时消息推送
- [ ] LDAP/AD 对接
- [ ] 子系统微前端嵌入
- [ ] 审计日志完整记录
