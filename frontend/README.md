# 前端配置说明

前端使用 Vue 3、Vite 和 Element Plus。配置入口是 `package.json`、`vite.config.js`、`src/main.js` 和 `src/router/index.js`。

## `package.json`

JSON 标准不支持注释，因此不要在此文件里加入 `//` 或 `/* ... */`，否则 npm 无法读取。主要配置含义如下：

- `scripts.dev`：启动本地开发服务器。
- `scripts.build`：生成生产构建文件。
- `scripts.preview`：本地预览生产构建结果。
- `dependencies`：页面运行时使用的 Vue、Element Plus、图标和路由。
- `devDependencies`：只在开发或构建阶段使用的 Vite 与 Vue 插件。

`package-lock.json` 是 npm 根据依赖自动生成的精确版本锁文件，同样是 JSON，不手工添加注释或改版本；修改依赖时使用 npm 命令后重新生成。

## 其他配置

- `vite.config.js`：Vue 编译插件、前端端口，以及 `/api` 到 Spring Boot 的开发代理。
- `src/main.js`：注册 Element Plus、Vue Router 和全局样式。
- `src/router/index.js`：配置后台页面路径和共享布局。
