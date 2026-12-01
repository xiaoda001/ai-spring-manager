# 后端 API

后端是 Spring Boot 单体服务，提供登录、JWT 认证、用户/角色/权限管理、操作日志和工作台统计。RBAC 接口权限由 Spring Security 方法授权执行；具体运行步骤、权限规则和 API 清单见项目根目录 [README.md](../README.md)。

## 本地运行

需要 JDK 17 或更高版本，以及本机已启动的 MySQL。项目自带 Maven Wrapper，会自动下载 Maven 3.10.2；无需全局安装 Maven。

首次运行先在本机 MySQL 中创建项目数据库。可在 MySQL Workbench 或命令行执行 `database/create-database.sql`。然后复制 `.env.example` 为项目根目录的 `.env`，填写本机 MySQL 的连接地址、用户名和密码；`.env` 已加入忽略规则，不会提交到 Git。

进入 `backend` 目录运行后端。

```powershell
.\mvnw.cmd spring-boot:run
```

接口（受保护接口需携带 `Authorization: Bearer <token>`）：

- `GET http://localhost:8080/api/health`
- `GET http://localhost:8080/api/users`
- `POST http://localhost:8080/api/users`
- `PUT http://localhost:8080/api/users/{id}`
- `PATCH http://localhost:8080/api/users/{id}/status`
- `DELETE http://localhost:8080/api/users/{id}`
- `POST http://localhost:8080/api/auth/login`
- `GET http://localhost:8080/api/auth/me`
- `GET/POST/PUT/PATCH/DELETE http://localhost:8080/api/roles`
- `GET/POST/PUT/PATCH/DELETE http://localhost:8080/api/permissions`
- `GET http://localhost:8080/api/audit-logs`
- `GET http://localhost:8080/api/dashboard/summary`

首次运行时 Flyway 会应用版本化迁移。原有数据库以 V1 为基线并执行 V2 回填用户-角色关系；当前本机数据库已迁移至 V2。数据库已有数据时，首次迁移前请先备份。Maven Wrapper 首次运行时可能需要下载 Maven 3.10.2。
