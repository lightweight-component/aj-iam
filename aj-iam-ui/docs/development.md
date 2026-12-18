# AJ-IAM 独立网站开发

```shell
npm run dev
npm run build
```

## 可配置列表与表单

`@ajax-js/configurable-widget` 提供 `ListMgr`、`FormMgr`、`ListLoader`、`FormLoader`、`ListInfo` 和 `FormInfo`。
管理页和加载器使用 `window.__AJ_DATASERVICE_CONFIG__.adminApiRoot`，本项目在 `index.html` 中将其设为 `window.config.dsApiRoot`。
`/list-info` 和 `/system/form-info`（别名 `/form-info`）使用新包的配置编辑页。
个人中心、请求和日期格式化均由 IAM 前端本地代码提供，无需安装 `@ajaxjs/ui` 或 `@ajaxjs/util`。

联调前请检查 Vite 代理目标。当前开发环境的写操作可能影响线上数据。

## 同步 configurable-widget

在 aj-iam-ui 目录执行以下任一命令。自定义相对路径以该目录为基准。

```shell
# 打包相邻仓库中的组件库并安装，包名和版本须与项目声明一致
npm run sync:widget
# 指定组件库源码目录
npm run sync:widget -- "D:/work/aj-configurable-widget"
# 恢复项目声明的 npm 发布版本
npm run sync:widget -- --registry
```

Windows 下也可以双击 `scripts\sync-configurable-widget.bat` 同步本地包，或运行
`scripts\sync-configurable-widget.bat --registry` 恢复发布版。
同步只安装到当前项目，不写入 package.json 或锁文件。随后会刷新 Vite 缓存、触发开发服务器重载并构建网站。
