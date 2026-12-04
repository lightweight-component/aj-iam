<template>
  <main v-if="access !== 'allowed'" style="padding: 48px; text-align: center;">
    <p v-if="access === 'checking'" role="status">正在验证后台访问权限…</p>
    <template v-else-if="access === 'denied'">
      <p role="alert">当前账号没有后台管理权限，禁止访问。</p>
      <Button type="primary" style="margin-top: 16px;" :loading="switchingAccount" @click="switchAccount">
        退出并切换账号
      </Button>
      <p v-if="switchAccountError" role="alert">{{ switchAccountError }}</p>
    </template>
    <p v-else-if="access === 'unavailable'" role="alert">暂时无法验证后台管理权限，请刷新后重试。</p>
    <Button v-else type="primary" @click="login">登录</Button>
  </main>
  <div v-else class="layout">
    <Layout :style="{ minHeight: '100vh' }">
      <Sider collapsible hide-trigger :width="224" :collapsed-width="78" v-model="isCollapsed">
        <Menu active-name="" theme="dark" width="auto" :class="menuitemClasses" style="margin-top: 64px;">
          <Submenu name="user">
            <template #title>
              <Icon type="ios-people" />
              用户管理
            </template>
            <MenuItem name="2-1" to="/user/list">
              <Icon type="ios-person"></Icon>
              <span>用户列表</span>
            </MenuItem>
            <MenuItem name="user-org" to="/user/org">
              <Icon type="ios-cube-outline"></Icon>
              <span>组织机构管理</span>
            </MenuItem>
            <MenuItem name="2-3" to="/user/login_log">
              <Icon type="md-key"></Icon>
              <span>登录日志</span>
            </MenuItem>
          </Submenu>

          <Submenu name="per">
            <template #title>
              <Icon type="ios-people" />
              角色权限
            </template>
            <MenuItem name="per-rbac" to="/permission/rbac">
              <Icon type="ios-person"></Icon>
              <span>角色管理</span>
            </MenuItem>
            <MenuItem name="per-user-role" to="/permission/user_role">
              <Icon type="ios-people"></Icon>
              <span>用户角色</span>
            </MenuItem>
            <MenuItem name="per-list" to="/permission/list">
              <Icon type="ios-list"></Icon>
              <span>权限管理</span>
            </MenuItem>
            <MenuItem name="per-module" to="/permission/module">
              <Icon type="md-apps"></Icon>
              <span>模块权限</span>
            </MenuItem>
            <MenuItem name="per-per" to="/permission/permission">
              <Icon type="ios-cube-outline"></Icon>
              <span>角色授权</span>
            </MenuItem>

          </Submenu>

          <Submenu name="auth">
            <template #title>
              <Icon type="md-aperture" />
              认证管理
            </template>
            <MenuItem name="2-4" to="/user/tenant">
              <Icon type="ios-contact-outline"></Icon>
              <span>租户管理</span>
            </MenuItem>
            <MenuItem name="2-5" to="/user/app">
              <Icon type="md-apps"></Icon>
              <span>应用管理</span>
            </MenuItem>
            <MenuItem name="2-6" to="/user/token">
              <Icon type="md-link"></Icon>
              <span>Token 管理</span>
            </MenuItem>
          </Submenu>

          <Submenu name="system">
            <template #title>
              <Icon type="ios-options" />
              系统管理
            </template>
            <MenuItem name="3-1" to="/system/list-mgr">
              <Icon type="ios-list"></Icon>
              <span>列表管理</span>
            </MenuItem>
            <MenuItem name="3-5" to="/system/form-mgr">
              <Icon type="ios-paper-outline" />
              <span>表单管理</span>
            </MenuItem>
            <MenuItem name="3-3" @click="$Message.info('TODO')">
              <Icon type="search"></Icon>
              <span>操作日志</span>
            </MenuItem>
          </Submenu>
        </Menu>
      </Sider>
      <Layout>

        <Header :style="{ background: '#fff', boxShadow: '0 2px 3px 2px rgba(0,0,0,.1)' }">
          <div style="float: right; cursor: pointer;" @click="$router.push('/user/profile')">
            <Avatar shape="square" :src="avatarUrl || '/images/empty-avatar.png'" /> {{ userLoginId }}
          </div>
          <span style="font-size:18px;font-weight: bold;letter-spacing: 1px;">AJ-IAM 管理后台</span>
        </Header>
        <Content :style="{ padding: '0 16px 16px' }">
          <Breadcrumb :style="{ margin: '16px 0' }">
            <BreadcrumbItem :to="$route.path === '/' ? undefined : '/'">首页</BreadcrumbItem>
            <BreadcrumbItem v-for="(label, index) in breadcrumbs" :key="index">{{ label }}</BreadcrumbItem>
          </Breadcrumb>
          <Card style="min-height: 600px;overflow: hidden;padding-bottom: 20px;">
            <router-view />
          </Card>
        </Content>
      </Layout>
    </Layout>
  </div>
</template>

<script lang="ts">
import { promptLogin, startLogin } from '../common/utils';

type Access = 'checking' | 'allowed' | 'unauthenticated' | 'denied' | 'unavailable';

export default {
  data() {
    return {
      access: 'checking' as Access,
      switchingAccount: false,
      switchAccountError: '',
      userLoginId: '',
      avatarUrl: '',
      isCollapsed: false
    };
  },
  computed: {
    breadcrumbs(): string[] {
      const labels = this.$route.meta.breadcrumbs;
      return Array.isArray(labels) ? labels : [];
    },
    menuitemClasses() {
      return [
        'menu-item',
        this.isCollapsed ? 'collapsed-menu' : ''
      ]
    }
  },
  methods: {
    login: startLogin,
    async switchAccount(): Promise<void> {
      if (this.switchingAccount) return;

      this.switchingAccount = true;
      this.switchAccountError = '';
      try {
        const response = await fetch('/iam_api/user_login/logout', {
          credentials: 'same-origin',
          cache: 'no-store'
        });
        if (!response.ok) throw new Error('退出请求失败');

        const result = await response.json();
        if (result !== true && !((result?.status === 1 || result?.status === true) && result.data === true))
          throw new Error('退出未成功');

        localStorage.removeItem('userInfo');
        localStorage.removeItem('isLoggedIn');
        startLogin();
      } catch {
        this.switchAccountError = '退出失败，请重试。';
        this.switchingAccount = false;
      }
    }
  },
  async mounted(): Promise<void> {
    try {
      const permissionResponse = await fetch('/iam_api/client/mod_per_check', {
        credentials: 'same-origin',
        cache: 'no-store'
      });

      if (permissionResponse.status === 401) {
        this.access = 'unauthenticated';
        promptLogin();
        return;
      }

      if (!permissionResponse.ok) {
        this.access = permissionResponse.status === 403 ? 'denied' : 'unavailable';
        return;
      }

      const permission = await permissionResponse.json();
      if (permission !== true && !((permission?.status === 1 || permission?.status === true) && permission.data === true)) {
        this.access = 'denied';
        return;
      }

      this.access = 'allowed';

      const response = await fetch(`${window.config.iamApi}/curr_user`);
      if (!response.ok) return;
      const result = await response.json();
      const user = result.data ?? result;
      if (typeof user.loginId !== 'string') return;

      this.userLoginId = user.loginId;
      this.avatarUrl = user.avatarBlob ? 'data:image/;base64,' + user.avatarBlob : '';
    } catch (error) {
      if (this.access === 'checking') this.access = 'unavailable';
      console.error('无法完成后台会话检查', error);
    }
  }
}
</script>

<style scoped>
.layout-con {
  height: 100%;
  width: 100%;
}

.menu-item span {
  display: inline-block;
  overflow: hidden;
  /* width: 75px;*/
  text-overflow: ellipsis;
  white-space: nowrap;
  vertical-align: bottom;
  transition: width .2s ease .2s;
}

.menu-item i {
  transform: translateX(0px);
  transition: font-size .2s ease, transform .2s ease;
  vertical-align: middle;
  font-size: 16px;
}

.collapsed-menu span {
  width: 0px;
  transition: width .2s ease;
}

.collapsed-menu i {
  transform: translateX(5px);
  transition: font-size .2s ease .2s, transform .2s ease .2s;
  vertical-align: middle;
  font-size: 22px;
}

.dev-run-preview .dev-run-preview-edit {
  display: none
}
</style>
