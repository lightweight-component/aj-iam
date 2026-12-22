# @ajax-js/iam-ui

适用于 Vue 3 和 View UI Plus 的用户角色、角色管理、权限管理和组织机构管理组件。

## 组件库

运行 `npm run build:lib` 生成 `target/npm`。网站仍用 `npm run dev` 和 `npm run build`，网站产物位于 `dist`。
运行 `npm pack` 会自动重建组件库。在 Vue 3 项目中用 `npm install <生成的 .tgz 路径>` 安装本地包。

宿主应用需在挂载之前执行 `app.use(ViewUIPlus)`，并在入口加载样式。

```ts
import ViewUIPlus from 'view-ui-plus';
import 'view-ui-plus/dist/styles/viewuiplus.css';
import '@ajax-js/configurable-widget/style.css';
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

角色管理抽屉中的用户详情使用 `@ajax-js/configurable-widget` 的 FormLoader。宿主需注册 Vue Router 4，并在入口加载前设置 `window.__AJ_DATASERVICE_CONFIG__.adminApiRoot`。表单配置 3 的 `infoApi` 应指向用户详情接口，组件会在路径末尾追加用户 ID。

## 组织机构管理

从包入口导入 `import { Organization } from '@ajax-js/iam-ui'`，使用 `<Organization api-root="/iam_admin_api" />`。可监听 `select-change` 获取所选组织的 `id` 和 `name`。


## 同步 aj-cfg-widget 库

  npm run sync:widget

## 用户选择器

`UserPicker` 默认单选。点击“选择”后，`v-model` 接收用户 ID，`select` 事件返回包含 id、loginId、realName、username、phone、email 的对象。

多选使用 `<UserPicker v-model="userIds" multiple />`，其中 `userIds` 初始化为 `ref<(number | string)[]>([])`。翻页、搜索和切换组织会保留勾选，表头全选只影响当前页。多选通过 `v-model` 返回 ID 数组，不触发单选的 `select` 事件，由宿主确认后提交。

```vue
<script setup lang="ts">
import { ref } from 'vue';
import { UserPicker } from '@ajax-js/iam-ui';

const userId = ref<string | number | null>(null);
</script>

<template>
  <UserPicker v-model="userId" api-root="/iam_admin_api" />
</template>
```

组织树使用 `/admin/org/list/-1`。用户列表使用 `/common_api/user/page_no`，每页 9 条。选择组织后发送 `q_org_id`，按回车或点击搜索发送 `keyword`。组合搜索需要后端支持按组织限定四字段匹配。
