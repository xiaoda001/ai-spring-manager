# AI Spring Manager

一个用于学习 Java 后台开发的全栈管理系统示例。项目把 Vue 3 管理台、Spring Boot API、MySQL 数据库和基于 JWT 的 RBAC 权限控制串成一个可以本机运行的完整流程。

## 项目界面

以下截图展示管理台的主要页面：登录、工作台、用户管理、角色管理、权限菜单和操作日志。

### 登录

![登录页面](docs/images/login.png)

### 工作台

![工作台页面](docs/images/dashboard.png)

### 用户管理

![用户管理页面](docs/images/users.png)

### 角色管理

![角色管理页面](docs/images/roles.png)

### 权限菜单

![权限菜单页面](docs/images/permissions.png)

### 操作日志

![操作日志页面](docs/images/audit-logs.png)

## 功能

- **登录与身份认证**：账号密码通过 BCrypt 摘要校验；登录成功后发放 1 小时有效的 JWT。前端通过 `Authorization: Bearer <token>` 调用受保护接口。
- **用户管理**：用户列表、新增、编辑、启停和删除；创建用户时保存密码摘要，并可给用户分配多个角色。
- **角色管理**：新增和编辑角色、独立授权分配角色权限、停用自定义角色、删除没有成员的自定义角色。
- **权限管理**：菜单权限和操作权限分开维护；系统内置权限不可删除、停用或更改权限标识、类型和路由，可通过调整角色授权控制访问。
- **操作日志与工作台**：管理操作记录写入 MySQL；工作台展示用户、角色、权限、登录和最近操作统计。
- **前后端权限联动**：前端按用户当前权限隐藏菜单和按钮并限制路由；后端对每个管理 API 执行细粒度授权。没有登录返回 401，已登录但缺少权限返回 403。

## RBAC 规则

用户可以拥有多个角色；角色授予菜单和操作权限。用户的有效权限是其**启用角色**所授予的**启用权限**的并集。每次后端请求都按数据库当前关系授权，所以移除角色、停用角色或调整授权会在下一次请求生效。

内置角色不能停用或删除。内置权限不能删除或停用，标识、类型和路由固定。自定义角色可以停用；有成员时必须先调整用户角色，才能删除。用户分配角色和角色分配权限都有独立权限码，默认仅系统管理员可以执行。管理员角色始终保留所有权限，避免权限配置把系统管理员锁在系统外。

| 权限范围 | 权限码 |
|---|---|
| 工作台 | `dashboard:view` |
| 用户 | `users:view`、`users:create`、`users:update`、`users:assign-roles`、`users:status`、`users:delete` |
| 角色 | `roles:view`、`roles:create`、`roles:update`、`roles:assign-permissions`、`roles:status`、`roles:delete` |
| 权限 | `permissions:view`、`permissions:create`、`permissions:update`、`permissions:status`、`permissions:delete` |
| 操作日志 | `logs:view` |

默认角色是系统管理员、运营专员、内容编辑和访客。系统管理员获得全部权限；运营专员默认可查看工作台、查看和编辑用户资料并启停账号，但不能新增用户或改分配角色；内容编辑和访客默认只有工作台查看权限。管理员可在角色管理页面调整自定义角色的授权。

## 技术栈

- 后端：Java 17、Spring Boot 4.0.10、Spring Security、JWT Resource Server、MyBatis 4.0.1、Flyway、MySQL。
- 前端：Vue 3.5、Vue Router 4、Vite 8、Element Plus 2.14.9，使用 JavaScript。
- 构建：Maven Wrapper 固定 Maven 3.10.2；前端依赖版本锁在 `frontend/package-lock.json`。

## 项目目录

```text
ai-spring-manager/
├─ backend/
│  ├─ src/main/java/com/aispringmanager/
│  │  ├─ auth/          登录、JWT 和当前用户信息
│  │  ├─ security/      API 认证、方法授权和授权查询
│  │  ├─ user/          用户资料与用户-角色关联
│  │  ├─ role/          角色和角色-权限关联
│  │  ├─ permission/    菜单权限与操作权限
│  │  ├─ audit/         操作日志
│  │  ├─ dashboard/     工作台统计
│  │  └─ health/        健康检查
│  ├─ src/main/resources/
│  │  ├─ application.yml
│  │  └─ db/migration/  Flyway 版本化数据库迁移
│  └─ pom.xml
├─ frontend/
│  └─ src/
│     ├─ api/           HTTP 请求和 Bearer Token
│     ├─ auth/          前端登录会话和权限读取
│     ├─ layouts/       管理台共用布局
│     ├─ router/        路由和菜单权限守卫
│     └─ views/         工作台、用户、角色、权限、日志和登录页面
├─ database/create-database.sql
├─ docs/                项目文档和截图
├─ .env.example         本机配置模板
└─ README.md
```

后端接口按 `Controller → Service → Mapper → MySQL` 分层：Controller 处理 HTTP 输入输出，Service 放业务规则，Mapper 使用 MyBatis 参数绑定访问数据库。

## 本机运行

需要 JDK 17、Node.js 和 MySQL 8。先创建数据库并准备根目录 `.env`：

1. 在本机 MySQL 中执行 `database/create-database.sql`，创建 `ai_spring_manager` 数据库。
2. 将 `.env.example` 复制为根目录 `.env`，填写 MySQL 用户名/密码、Base64 JWT 密钥和初始管理员密码。JWT 密钥解码后至少 32 字节。
3. 启动后端：

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

4. 在另一个终端启动前端：

   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

5. 打开 `http://localhost:5173`。前端 Vite 会把 `/api` 请求代理到 `http://localhost:8080`。

首次启动时，Flyway 管理数据库版本。当前本机项目数据库已执行至 V4。V2 增加用户-角色关联和内置标记，并根据旧 `sys_user.role_name` 回填；V3 增加用户角色分配权限；V4 将其规范为 `users:assign-roles`，并新增角色权限分配权限 `roles:assign-permissions`。这两个高风险操作默认仅系统管理员可用。旧列暂时保留；没有匹配旧角色的用户会得到无权限的迁移角色，供管理员检查和重新授权。数据库中已有数据时，首次迁移前应先备份。

## 主要 API

| 方法 | 路径 | 所需权限 |
|---|---|---|
| `POST` | `/api/auth/login` | 公开 |
| `GET` | `/api/auth/me` | 已登录 |
| `GET` | `/api/health` | 公开 |
| `GET/POST` | `/api/users` | `users:view` / `users:create` + `users:assign-roles` |
| `GET` | `/api/users/assignable-roles` | `users:assign-roles` |
| `PUT/PATCH/DELETE` | `/api/users/{id}`、`/api/users/{id}/status` | `users:update`（角色变更另需 `users:assign-roles`）、`users:status`、`users:delete` |
| `GET/POST/PUT/PATCH/DELETE` | `/api/roles` | `roles:view/create/update/status/delete`（权限变更另需 `roles:assign-permissions`） |
| `GET` | `/api/roles/assignable-permissions` | `roles:assign-permissions` |
| `GET/POST/PUT/PATCH/DELETE` | `/api/permissions` | `permissions:view/create/update/status/delete` |
| `GET` | `/api/dashboard/summary` | `dashboard:view` |
| `GET` | `/api/audit-logs` | `logs:view` |

登录响应和 `GET /api/auth/me` 会返回当前角色及有效权限码。JWT 只标识用户，不保存角色权限快照；后端 `@PreAuthorize` 通过授权查询读取当前数据库状态。

## 验证

运行后端授权测试和 SpotBugs 静态缺陷检查：

```powershell
cd backend
.\mvnw.cmd test
.\mvnw.cmd compile spotbugs:check
```

SpotBugs 检查编译后的 Java 字节码中的常见缺陷模式；Medium 级提醒会显示在报告中，High 级问题会使命令失败。前端运行 ESLint 检查和生产构建：

```powershell
cd frontend
npm run lint
npm run build
```

ESLint 检查 JavaScript 和 Vue 单文件组件中的基础错误与 Vue 用法。静态检查结果需要结合需求测试和代码评审判断，不能代替它们。

## 配置与安全

- `.env` 已加入 `.gitignore`；不要提交真实数据库密码、JWT 密钥或管理员初始密码。
- 初始管理员密码只在首次创建凭据时使用，数据库存储 BCrypt 摘要；重启不会重置密码。
- 前端隐藏菜单和按钮只改善使用体验，不能代替后端权限检查。
- 当前权限粒度覆盖菜单和 API 操作，不包含按数据行或部门范围过滤。

## 开发约定

代码按项目根目录 [AGENTS.md](AGENTS.md) 的约定保持直白、可读。`.ppd/` 保存本地规划和进度笔记，由 `.gitignore` 忽略。
