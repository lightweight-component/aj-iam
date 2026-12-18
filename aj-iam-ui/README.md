# @ajax-js/iam-ui

适用于 Vue 3 和 View UI Plus 的用户角色、角色管理和权限管理组件。

## 组件库

运行 `npm run build:lib` 生成 `target/npm`。网站仍用 `npm run dev` 和 `npm run build`，网站产物位于 `dist`。
运行 `npm pack` 会自动重建组件库。在 Vue 3 项目中用 `npm install <生成的 .tgz 路径>` 安装本地包。

宿主应用需在挂载之前执行 `app.use(ViewUIPlus)`，并在入口加载样式。

```ts
import ViewUIPlus from 'view-ui-plus';
import 'view-ui-plus/dist/styles/viewuiplus.css';
import '@ajax-js/iam-ui/style.css';
```

```vue
<script setup lang="ts">
import { UserRole } from '@ajax-js/iam-ui';
</script>

<template>
  <UserRole api-root="/iam_admin_api" />
</template>
```

组件挂载时读取接口前缀，依次使用 apiRoot、window.config?.iamApi、/iam_admin_api。
请求携带 Cookie，宿主需提供可访问的 IAM 接口和有效登录会话。

同一入口还可导入 `RoleTreeTable`（角色管理）和 `PermissionList`（权限管理），均支持可选的 `api-root`。这两个页面在接口返回 401 时沿用 IAM 的登录提示和跳转逻辑。

```vue
<script setup lang="ts">
import { RoleTreeTable, PermissionList } from '@ajax-js/iam-ui';
</script>

<template>
  <RoleTreeTable api-root="/iam_admin_api" />
  <PermissionList api-root="/iam_admin_api" />
</template>
```
