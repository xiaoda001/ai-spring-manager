# 项目开发约定

本项目通过 AI 辅助编写 Java 后台管理系统；开发者会阅读生成的代码来学习 Java。请同时满足“能维护”和“容易读懂”。

## 开始编码前

- 先检查项目实际使用的 Java、Spring Boot、构建工具和依赖版本，并沿用已有配置；不要猜测或擅自升级版本。
- 一次只完成一个小而完整的功能。先说明涉及的文件和做法，再实现。
- 不要为了“通用”提前加入微服务、复杂设计模式或项目尚未使用的框架。

## Java 代码

- 以 [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html) 为格式基线；统一格式化，不要在同一文件混用风格。
- 包名使用小写；类名使用 `UpperCamelCase`；方法和字段使用 `lowerCamelCase`；常量使用 `UPPER_SNAKE_CASE`。
- 控制语句始终写大括号。一个 Java 文件只放一个主要的顶层类型。
- 为了帮助初学者，优先写出局部变量的明确类型；暂不使用读者尚未学过的语法糖，除非项目已有一致用法或它能明显简化代码。
- 方法聚焦于一个职责。优先直白、易跟读的实现；不为了少几行而压缩逻辑，也不添加没有实际用途的抽象。
- 注释解释原因、约束或容易误解的业务规则，不重复翻译代码。
- 注释优先使用中文说明关键调用关系、框架行为和业务约束；不要求每个字段或简单语句都写注释。
- 配置文件使用中文注释说明端口、环境变量、依赖或代理等不直观设置；JSON 不支持注释时，在同目录 README 解释字段，不破坏文件格式。

## Spring Boot 与 MyBatis 分层

- 单体后台优先使用简单的分层结构：`controller` 处理 HTTP 输入输出，`service` 放业务规则，MyBatis `mapper` 负责映射和数据访问。
- 用请求/响应 DTO 作为接口边界；不要直接把数据库实体当作 API 输入输出。
- SQL 保持可读；使用 MyBatis 参数绑定（`#{...}`），不要把未经信任的输入拼进 SQL 字符串。
- 业务规则和数据校验不能只放在前端。接口输入使用适当的校验，服务层负责关键业务约束。
- 事务放在清楚的业务操作边界上，避免把一整个请求链路或无关操作包进事务。
- 配置放在外部配置中；有结构的一组配置优先使用 `@ConfigurationProperties`。凭据和密钥不得硬编码进代码或提交到仓库。

## Vue 前端

- 页面使用 Vue 3 单文件组件和 JavaScript；未确认引入 TypeScript 前不要自行迁移。
- 表格、表单、菜单、提示和弹窗等常见后台控件优先使用 Element Plus；只为页面布局和品牌样式编写必要 CSS。
- 组件库版本以 `frontend/package-lock.json` 为准；不要无理由升级依赖。

## 登录与权限

- 使用 Spring Security 处理身份验证和访问授权。清楚区分“用户是谁”（认证）和“用户能做什么”（授权）。
- 后台权限先使用易理解的 RBAC 关系：用户关联角色，角色关联权限。权限检查以后端为准，前端隐藏按钮只改善界面，不构成安全控制。
- 按接口设置访问规则；对关键业务操作，在服务方法边界再次检查细粒度权限。未明确允许的访问默认拒绝。
- 权限规则需要可验证：新增或修改权限时，说明允许访问和拒绝访问的场景，并为两种情况准备测试。
- Spring Boot Security starter 默认不会开启方法级授权；若使用 `@PreAuthorize` 等方法授权，需要显式启用 `@EnableMethodSecurity`。

## AI 生成代码的交付方式

每次改动完成后，用简短说明告诉学习者：

1. 改了什么，以及每个主要文件负责什么；
2. 这段代码涉及的 Java/Spring 知识点；
3. 如何运行或手动验证；若没有实际运行检查，要明确说明。

涉及行为变化时，提供针对该行为的测试。不要声称没有实际执行的测试已经通过。

## 当前项目状态

项目已有 Vue 3 + Element Plus 管理台、Spring Boot 健康接口，以及 MySQL + MyBatis 用户管理接口。Maven Wrapper 固定为 3.10.2；数据库连接使用本机 MySQL `localhost:3306`，凭据放在根目录 `.env`。本机数据库连接、健康接口、用户列表和前端代理均已验证。认证和 RBAC 未完成。当前技术基线见 `.ppd/02-architecture/architecture.md`；其中明确标为“建议/假设”的内容尚未视为最终需求。

## 参考资料

- [Java 代码风格：Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- [Spring Boot 配置](https://docs.spring.io/spring-boot/how-to/properties-and-configuration.html)
- [Spring Security 授权](https://docs.spring.io/spring-security/reference/features/authorization/index.html)
- [Spring Security 方法级授权](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)
