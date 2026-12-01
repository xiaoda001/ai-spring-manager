# Java 后台项目开发规范（学习版）

## 这份规范解决什么问题

AI 可以帮忙写代码，但代码要让项目维护者看得懂、学得会，也要避免后台权限只做在页面上。这里先定下 Java 格式、Spring Boot 分层、权限和 AI 交付说明的共同做法。

当前项目包含 Spring Boot 健康接口、MySQL + MyBatis 用户 API 和 Vue 3 + Element Plus 管理界面。功能仍处于学习型原型阶段；认证和 RBAC 尚未实现。项目技术基线见 `.ppd/02-architecture/architecture.md`。

## 代码格式和命名

采用 Google Java Style Guide 作为格式基线。统一缩进、括号和换行风格；包名小写，类名 `UpperCamelCase`，方法和字段 `lowerCamelCase`，常量 `UPPER_SNAKE_CASE`。控制语句总是使用大括号。

为了便于学习，初期优先写明确的变量类型和直接的控制流程。一个方法做好一件事；注释说明业务原因，不逐行复述代码。避免为抽象而抽象。

项目注释使用中文，重点解释调用边界、框架行为、安全约束和不直观的业务规则。类、方法和普通赋值等读代码即可理解的内容不重复写注释。

配置文件也用中文注释解释端口、环境变量、依赖和代理等不直观设置。JSON 标准不允许注释，因此由同目录 README 说明字段，不在 JSON 中插入非标准注释。

## 一个功能怎样经过后端

可以把请求看成一张表单在后端的旅程：

```text
HTTP 请求 → Controller → Service → MyBatis Mapper → 数据库
                ↓           ↓
             DTO/校验     业务规则/权限
```

- **Controller**：接收请求、做接口输入校验、返回响应；不堆业务规则。
- **Service**：组织业务步骤，执行关键业务校验和权限判断，并定义事务边界。
- **Mapper**：把 Java 方法映射到 SQL，读取或保存数据。
- **DTO**：接口专用的请求和响应形状。数据库实体留在数据层，不直接暴露给 API。

SQL 用 `#{...}` 绑定参数，不把用户输入拼进 SQL 字符串。先用原生 MyBatis 学会读 SQL，不默认加 MyBatis-Plus。

这是当前单体应用的简单起点。先让一个应用内的边界清楚；是否拆微服务等需求真实出现后再讨论。

## Vue 页面组件

前端使用 Vue 3 单文件组件和 JavaScript。表格、表单、菜单、提示、弹窗等通用后台控件优先使用 Element Plus；项目特有的页面布局再用少量 CSS 调整。依赖版本以 `frontend/package-lock.json` 为准。

## 权限基本规则

认证回答“你是谁”，授权回答“你能做什么”。使用 Spring Security 做后端访问控制；页面上隐藏菜单或按钮不能替代后端检查。

首版可以用 RBAC：

```text
用户 → 角色 → 权限
```

例如，用户拥有“用户管理员”角色，该角色被授予 `user:read` 和 `user:edit` 权限。接口入口可以限制哪些请求能进入；关键业务方法也可以检查细粒度权限。没有明确允许的访问应当被拒绝。

注意：只加入 Spring Security starter 并不会自动开启方法级授权。若使用 `@PreAuthorize`，要显式启用 `@EnableMethodSecurity`，并通过允许/拒绝两类场景验证规则。

## 配置与密钥

环境相关设置不要写死在 Java 代码里。配置结构较多时使用有类型的 `@ConfigurationProperties`，便于集中查看和校验；密码、令牌、数据库凭据不写入源码或提交到仓库。

## AI 辅助开发的学习节奏

每次只做一个可运行的小功能。AI 完成后应说明改动文件、代码职责、涉及的 Java/Spring 知识点和验证方法。学习者可以先读 Controller 到 Service 的调用，再看 Repository 如何访问数据；不懂的语法先用小例子解释。

对权限行为，至少思考两个问题：有权限的用户能否完成操作？没有权限的用户是否会被后端拒绝？

## 规范来源

- Google Java 格式和命名基线：[Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- Spring Boot 外部化配置：[Spring Boot Configuration](https://docs.spring.io/spring-boot/how-to/properties-and-configuration.html)
- Spring Security 的请求级与方法级授权：[Authorization](https://docs.spring.io/spring-security/reference/features/authorization/index.html)、[Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)
