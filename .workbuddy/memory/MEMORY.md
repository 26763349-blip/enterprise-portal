# 项目长期记忆

## 企业内部门户项目
- **技术栈**：前端 Vue 3 + Vite + Element Plus + Pinia，后端 Spring Boot 3.4.5 + Java 21 + MyBatis-Plus 3.5.9 + JJWT 0.11.5 + H2(开发)
- **核心模块**：SSO 单点登录（Keycloak/OAuth2）、RBAC 权限、组织架构、待办聚合、新闻通知、应用广场
- **项目位置**：portal-frontend/ 和 portal-backend/
- **状态**：管理后台基础功能完成（组织架构/用户/角色/权限管理）✅，待进入其他模块开发
- **启动命令**：
  - 后端：`cd portal-backend && JAVA_HOME=/opt/homebrew/opt/openjdk@21 /opt/homebrew/bin/mvn spring-boot:run -Dspring-boot.run.profiles=dev`
  - 前端：`cd portal-frontend && npm run dev`
- **测试账号**：admin/admin123, zhangsan/admin123, lisi/admin123
- **关键踩坑记录**：
  - schema-h2.sql 必须与 Entity 字段完全匹配（字段名、类型）
  - Permission 实体没有 deleted 字段，SQL 查询不要引用 p.deleted
  - Spring Security 白名单需包含 /api/debug/** 等调试接口
  - H2 数据库文件在 data/ 目录，出问题时 rm -rf data/ 重置
  - DataInitializer 用 ApplicationRunner + selectCount 检查是否已有数据
  - DataInitializer 跳过初始化时，用 ensureSystemPermissions() 增量补插缺失权限
  - getUserMenus 的 permissions 列表需包含所有有 code 的权限（含 menu 类型），不能只返回 button 类型
  - 重启后端前必须先 kill 旧进程（8080 端口），否则新进程会分配随机端口
  - 沙箱限制 kill 命令，需要用户手动执行
