<template>
  <div class="holder">
    <h2 style="margin-bottom: 25px">
      用户角色管理
      <span>角色管理是将所有权限进行分类，形成角色，什么样的角色该拥有什么样的权限，分配给相应的管理人员</span>
    </h2>

    <Button type="primary" style="margin-bottom: 10px" @click="createRole()">新建顶级角色</Button>

    <Table row-key="id" :columns="columns" :data="rows" :loading="loading" border size="small">
      <template #action="{ row }">
        <Button size="small" icon="md-add" type="success" @click="createRole(row)">新建</Button>
        <Button size="small" icon="md-create" type="info" @click="editRole(row)">编辑</Button>
        <Poptip transfer placement="left">
          <Button size="small" icon="md-trash" type="error">删除</Button>
          <template #content>
            <b>请选择删除模式：</b>
            <p>- 仅删除没有子角色的当前角色。</p>
            <p>- 删除当前角色及其所有下级角色。</p>
            <br />
            <div style="text-align: center">
              <Button size="small" type="primary" :disabled="!!row.children?.length" @click="confirmDelete(row)">删除该角色</Button>
              <Button size="small" type="primary" @click="confirmDelete(row)">删除所有角色</Button>
            </div>
          </template>
        </Poptip>
        <Button size="small" type="warning" @click="openRoleUsers(row.id, row.name)">查看用户</Button>
        <Button size="small" type="primary" @click="pickerRole = row">分配用户</Button>
      </template>
    </Table>

    <Modal v-if="pickerRole" :model-value="true" :title="'分配用户 · ' + pickerRole.name" width="960" :closable="!assigning" :mask-closable="!assigning" :esc-closable="!assigning" @on-cancel="closePicker">
      <Alert v-if="assignError" type="error" show-icon>{{ assignError }}</Alert>
      <UserPicker v-model="pickedUserIds" multiple :api-root="apiRoot" />
      <Spin v-if="assigning" fix />
      <template #footer>
        <span style="float: left">
          已选 {{ pickedUserIds.length }} 人
          <Button type="text" :disabled="assigning || !pickedUserIds.length" @click="pickedUserIds = []">清空选择</Button>
        </span>
        <Button :disabled="assigning" @click="closePicker">取消</Button>
        <Button type="primary" :disabled="!pickedUserIds.length" :loading="assigning" @click="assignUsers">确定</Button>
      </template>
    </Modal>

    <Drawer v-model="usersVisible" :title="'角色「' + usersRoleName + '」下的用户'" :width="75">
      <Input v-model="userKeyword" class="user-search" placeholder="账号、用户名、手机、邮箱" search clearable enter-button="搜索" @on-search="searchRoleUsers" @on-clear="searchRoleUsers('')" />
      <Alert v-if="usersError" type="error" show-icon>
        {{ usersError }}
        <Button size="small" @click="loadRoleUsers(usersPage)">重试</Button>
      </Alert>
      <Table border size="small" :columns="userColumns" :data="users" :loading="usersLoading" :no-data-text="usersError ? '加载失败' : appliedKeyword ? '未找到匹配的用户' : '该角色下暂无用户'">
        <template #userActions="{ row }">
          <a @click="detailUserId = row.id">查看用户</a>
          <Divider type="vertical" />
          <a @click="confirmRemoveUserRole(row)" class="red">删除角色</a>
        </template>
      </Table>
      <Page class="users-pagination" :model-value="usersPage" :page-size="usersPageSize" :total="usersTotal" show-total show-elevator @on-change="loadRoleUsers" />
    </Drawer>

    <Modal v-model="removeVisible" title="确认删除角色" :closable="!removing" :mask-closable="!removing" :esc-closable="!removing">
      <p v-if="removal">确定解除用户「{{ removal.account }}」（ID {{ removal.userId }}）与角色「{{ removal.roleName }}」的关联吗？</p>
      <p>用户和角色都会保留，该用户的其他角色不受影响。</p>
      <Alert v-if="removeError" type="error" show-icon>{{ removeError }}</Alert>
      <template #footer>
        <Button :disabled="removing" @click="removeVisible = false">取消</Button>
        <Button type="error" :loading="removing" @click="removeUserRole">确认解除</Button>
      </template>
    </Modal>
    <UserDetailModal v-model="detailUserId" />

    <Modal v-model="showEditor" :title="editorTitle" width="650" :closable="!saving" :mask-closable="!saving">
      <p v-if="editingId === null && form.parentId === ROOT_ROLE">你将新建顶级的角色。</p>
      <p v-else-if="editingId === null">你将在所选父角色下新建子角色。</p>

      <Form v-if="showEditor" ref="roleForm" :rules="roleRules" :label-width="100" :model="form" style="margin: 5%">
        <FormItem label="父亲角色" v-if="editingId !== null || form.parentId !== ROOT_ROLE">
          <Select v-model="form.parentId">
            <Option v-if="editingId !== null" :value="ROOT_ROLE">顶级角色</Option>
            <Option v-for="parent in parentOptions" :key="parent.id" :value="parent.id">
              {{ parent.label }}
            </Option>
          </Select>
        </FormItem>
        <FormItem label="角色名称" prop="name">
          <Input v-model="form.name" placeholder="名称为必填" />
        </FormItem>
        <FormItem label="角色编码" prop="code">
          <Input v-model="form.code" placeholder="角色编码，选填" />
        </FormItem>
        <FormItem label="角色说明" prop="content">
          <Input type="textarea" v-model="form.content" :rows="4" placeholder="简介、说明、备注，选填" />
        </FormItem>
        <FormItem v-if="form.parentId !== ROOT_ROLE">
          <Checkbox v-model="form.isInheritedParent">继承父级权限</Checkbox>
        </FormItem>
        <FormItem label="角色状态">
          <RadioGroup v-model="form.stat">
            <Radio :label="0">启用</Radio>
            <Radio :label="2">禁用</Radio>
          </RadioGroup>
        </FormItem>
      </Form>
      <template #footer>
        <Button :disabled="saving" @click="showEditor = false">取消</Button>
        <Button type="primary" :loading="saving" @click="saveRole">保存</Button>
      </template>
    </Modal>
  </div>
</template>

<script lang="ts">
import { defineComponent, h } from 'vue';
import UserDetailModal from './UserDetailModal.vue';
import UserPicker from '../component/UserPicker.vue';
import { promptLogin } from '../../common/utils';
import { UserRole_List } from './list-cfg';

const ROOT_ROLE: number = -1;

type RoleUser = {
  id: number;
  loginId?: string;
  username?: string;
  phone?: string;
  email?: string;
};

type RoleNode = {
  id: number;
  parentId: number;
  title: string;
  code?: string | null;
  content?: string;
  permissionValue?: string;
  moduleValue?: string;
  updateDate?: string | number | null;
  children?: RoleNode[];
};

type RoleRow = Omit<RoleNode, 'children'> & {
  name: string;
  _showChildren: boolean;
  children?: RoleRow[];
};

function toTableRows(nodes: RoleNode[]): RoleRow[] {
  return nodes.map(({ children, ...node }) => ({
    ...node,
    name: node.title,
    _showChildren: true,
    ...(children?.length ? { children: toTableRows(children) } : {}),
  }));
}

function formatUpdateDate(value: RoleNode['updateDate']): string {
  if (typeof value === 'string') return value.replace('T', ' ').slice(0, 16);

  if (typeof value === 'number' && Number.isFinite(value)) return new Date(value).toLocaleString('zh-CN', { dateStyle: 'short', timeStyle: 'short' });

  return '';
}

async function request<T>(apiRoot: string, path: string, method = 'GET', data?: object): Promise<T> {
  const response = await fetch(apiRoot.replace(/\/$/, '') + path, {
    credentials: 'include',
    method,
    ...(data ? { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) } : {}),
  });

  if (response.status === 401) {
    promptLogin();
    throw new Error('请先登录');
  }

  const result = await response.json().catch(() => null);
  if (!response.ok || !result?.status || result.data === false) throw new Error(result?.message || '角色请求失败');

  return result.data as T;
}

export default defineComponent({
  components: { UserDetailModal, UserPicker },
  props: {
    apiRoot: { type: String, default: () => window.config?.iamApi ?? '/iam_admin_api' },
  },
  data() {
    return {
      ROOT_ROLE,
      usersVisible: false,
      pickerRole: null as RoleRow | null,
      pickedUserIds: [] as (number | string)[],
      assigning: false,
      assignError: '',
      detailUserId: null as number | null,
      usersRoleId: null as number | null,
      usersRoleName: '',
      userKeyword: '',
      appliedKeyword: '',
      users: [] as RoleUser[],
      usersLoading: false,
      usersError: '',
      usersPage: 1,
      usersPageSize: 10,
      usersTotal: 0,
      usersRequestId: 0,
      removal: null as { userId: number; account: string; roleId: number; roleName: string } | null,
      removeVisible: false,
      removing: false,
      removeError: '',
      userColumns: [
        { title: 'ID', key: 'id', width: 80, align: 'center' },
        { title: '账号', key: 'loginId', minWidth: 120, tooltip: true },
        { title: '用户名', key: 'username', minWidth: 110, tooltip: true },
        { title: '手机', key: 'phone', minWidth: 130 },
        { title: '邮箱', key: 'email', minWidth: 160, tooltip: true },
        { title: '操作', slot: 'userActions', width: 200, align: 'center' },
      ],
      rows: [] as RoleRow[],
      columns: [
        { title: '#', width: 80, align: 'center', key: 'id' },
        ...UserRole_List,
        { title: '角色编码', key: 'code', minWidth: 120, align: 'center' },
        { title: '权限总值', key: 'permissionValue', minWidth: 100, align: 'center' },
        { title: '模块权限总值', key: 'moduleValue', minWidth: 100, align: 'center' },
        {
          title: '修改日期',
          align: 'center',
          width: 150,
          render: (_render: typeof h, { row }: { row: RoleRow }) => h('span', formatUpdateDate(row.updateDate)),
        },
        { title: '编辑', align: 'center', width: 420, slot: 'action' },
      ],
      loading: false,
      loadingEditor: false,
      showEditor: false,
      roleRules: {
        name: [{ required: true, whitespace: true, message: '请输入角色名称', trigger: 'blur' }],
      },
      saving: false,
      deleting: false,
      editingId: null as number | null,
      form: { parentId: ROOT_ROLE, name: '', content: '', code: '', isInheritedParent: true, stat: 0 },
    };
  },
  computed: {
    editorTitle(): string {
      if (this.editingId !== null) return '编辑[' + this.form.name + ']';

      return this.form.parentId === ROOT_ROLE ? '新建顶级节点' : '新建子角色';
    },
    parentOptions(): { id: number; label: string }[] {
      const options: { id: number; label: string }[] = [];
      const visit = (rows: RoleRow[], depth = 0) => {
        for (const row of rows) {
          if (row.id === this.editingId) continue;
          options.push({ id: row.id, label: '　'.repeat(depth) + (depth ? '└─' : '') + row.name });
          if (row.children) visit(row.children, depth + 1);
        }
      };
      visit(this.rows);
      return options;
    },
  },
  mounted() {
    void this.loadRoles();
  },
  methods: {
    closePicker() {
      this.pickerRole = null;
      this.pickedUserIds = [];
      this.assignError = '';
    },
    async assignUsers() {
      if (!this.pickerRole || this.assigning || !this.pickedUserIds.length) return;
      const roleId = this.pickerRole.id;
      this.assigning = true;
      this.assignError = '';
      try {
        const saved = await request<boolean>(this.apiRoot, `/admin/one_role_to_users/${roleId}`, 'POST', this.pickedUserIds);
        if (saved !== true) throw new Error('分配用户失败');
        this.closePicker();
        this.$Message.success('分配用户成功');
      } catch (error) {
        this.assignError = error instanceof Error ? error.message : '分配用户失败';
      } finally {
        this.assigning = false;
      }
    },
    openRoleUsers(roleId: number, roleName: string) {
      this.usersRoleId = roleId;
      this.usersRoleName = roleName;
      this.usersVisible = true;
      this.searchRoleUsers('');
    },
    searchRoleUsers(keyword: string) {
      this.userKeyword = keyword.trim();
      this.appliedKeyword = this.userKeyword;
      this.usersTotal = 0;
      void this.loadRoleUsers(1);
    },
    async loadRoleUsers(page: number) {
      if (this.usersRoleId === null) return;
      const requestId = ++this.usersRequestId;
      this.usersPage = page;
      this.usersLoading = true;
      this.usersError = '';
      this.users = [];
      try {
        const params = new URLSearchParams({ pageNo: String(page), pageSize: String(this.usersPageSize) });
        if (this.appliedKeyword) params.set('keyword', this.appliedKeyword);
        const path = `/admin/list_user_by_role_id/${this.usersRoleId}?${params}`;
        const result = await request<{ list: RoleUser[]; totalCount: number }>(this.apiRoot, path);
        if (requestId !== this.usersRequestId) return;
        if (!Array.isArray(result?.list)) throw new Error('用户列表数据格式异常');
        this.users = result.list;
        this.usersTotal = result.totalCount ?? 0;
      } catch (error) {
        if (requestId === this.usersRequestId) this.usersError = error instanceof Error ? error.message : '获取角色用户失败';
      } finally {
        if (requestId === this.usersRequestId) this.usersLoading = false;
      }
    },
    confirmRemoveUserRole(row: RoleUser) {
      if (this.usersRoleId === null || this.removing) return;
      this.removal = {
        userId: row.id,
        account: row.loginId || row.username || String(row.id),
        roleId: this.usersRoleId,
        roleName: this.usersRoleName,
      };
      this.removeError = '';
      this.removeVisible = true;
    },
    async removeUserRole() {
      if (!this.removeVisible || !this.removal || this.removing) return;
      const { roleId, userId } = this.removal;
      this.removing = true;
      this.removeError = '';
      try {
        const removed = await request<boolean>(this.apiRoot, `/admin/role_to_user/${roleId}/${userId}`, 'DELETE');
        if (removed !== true) throw new Error('未能解除关联，请刷新列表后重试');

        this.removeVisible = false;
        this.$Message.success('已解除用户与角色的关联');
        if (this.usersVisible && this.usersRoleId === roleId) {
          const lastPage = Math.max(1, Math.ceil((this.usersTotal - 1) / this.usersPageSize));
          await this.loadRoleUsers(Math.min(this.usersPage, lastPage));
        }
      } catch (error) {
        this.removeError = error instanceof Error ? error.message : '解除关联失败';
      } finally {
        this.removing = false;
      }
    },
    async loadRoles() {
      this.loading = true;
      try {
        this.rows = toTableRows(await request<RoleNode[]>(this.apiRoot, '/permission/role_tree'));
      } catch (error) {
        this.showError(error);
      } finally {
        this.loading = false;
      }
    },
    createRole(parent?: RoleRow) {
      if (this.loadingEditor) return;
      this.editingId = null;
      this.form = { parentId: parent?.id ?? ROOT_ROLE, name: '', code: '', content: '', isInheritedParent: true, stat: 0 };
      this.showEditor = true;
    },
    async editRole(row: RoleRow) {
      if (this.loadingEditor) return;
      this.loadingEditor = true;

      try {
        const role = await request<Role & { parentId: number; code?: string | null }>(this.apiRoot, '/common_api/role/' + row.id);
        this.editingId = row.id;
        this.form = {
          parentId: role.parentId ?? row.parentId ?? ROOT_ROLE,
          name: role.name,
          code: role.code ?? row.code ?? '',
          content: role.content ?? '',
          isInheritedParent: !!role.isInheritedParent,
          stat: Number(role.stat ?? 0),
        };
        this.showEditor = true;
      } catch (error) {
        this.showError(error);
      } finally {
        this.loadingEditor = false;
      }
    },
    async saveRole() {
      if (this.saving) return;
      this.saving = true;
      try {
        const roleForm = this.$refs.roleForm as { validate(): Promise<boolean> };
        if (!(await roleForm.validate())) return;

        const id = this.editingId;
        const data = { ...this.form, name: this.form.name.trim(), ...(id === null ? {} : { id }) };
        if (data.parentId === ROOT_ROLE) data.isInheritedParent = false;

        await request(this.apiRoot, '/common_api/role', id === null ? 'POST' : 'PUT', data);
        this.showEditor = false;
        this.$Message.success(id === null ? '创建成功' : '修改成功');
        await this.loadRoles();
      } catch (error) {
        this.showError(error);
      } finally {
        this.saving = false;
      }
    },
    confirmDelete(row: RoleRow) {
      if (this.deleting) return;
      this.$Modal.confirm({
        title: '删除角色',
        render: (render: typeof h) => render('p', `确定删除「${row.name}」吗？下级角色也会被删除。`),
        onOk: () => this.deleteRole(row.id),
      });
    },
    async deleteRole(id: number) {
      if (this.deleting) return;
      this.deleting = true;
      try {
        await request(this.apiRoot, '/permission/role/' + id, 'DELETE');
        this.$Message.success('删除成功');
        await this.loadRoles();
      } catch (error) {
        this.showError(error);
      } finally {
        this.deleting = false;
      }
    },
    showError(error: unknown) {
      this.$Message.error(error instanceof Error ? error.message : '角色请求失败');
    },
  },
});
</script>

<style scoped>
.user-search {
  max-width: 380px;
  margin-bottom: 16px;
}

.users-pagination {
  margin-top: 16px;
  text-align: right;
}

Button {
  margin-right: 10px;
}

.red {
  color: red;
}
</style>
