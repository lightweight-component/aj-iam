<template>
  <section class="user-picker">
    <Input v-model="searchText" class="search" search clearable enter-button="搜索"
      placeholder="账号/用户名/真实姓名/手机/邮箱" aria-label="搜索用户" @on-search="search" @on-clear="search('')" />
    <div class="layout">
      <aside>
        <button type="button" class="all" :class="{ active: orgId === null }" @click="showAll">全部组织</button>
        <Alert v-if="orgError" type="error">{{ orgError }} <Button size="small" @click="loadOrgs">重试</Button></Alert>
        <p v-else-if="orgLoading">正在加载组织…</p>
        <Tree v-else :data="orgs" empty-text="暂无组织" @on-select-change="selectOrg" />
      </aside>
      <div class="results">
        <Alert v-if="error" type="error">{{ error }} <Button size="small" @click="loadUsers(page)">重试</Button></Alert>
        <Table border size="small" :columns="columns" :data="tableRows" :loading="loading"
          @on-selection-change="updateSelection"
          :no-data-text="error ? '加载失败' : '暂无匹配的用户'">
          <template v-if="!multiple" #action="{ row }">
            <Button size="small" :type="selection === row.id ? 'success' : 'primary'"
              :disabled="selection === row.id" @click.stop="selectUser(row)">
              {{ selection === row.id ? '已选择' : '选择' }}
            </Button>
          </template>
        </Table>
        <Page class="pages" :model-value="page" :page-size="pageSize" :total="total" show-total
          @on-change="loadUsers" />
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { XhrFetch } from '../../common/http';

type Id = number | string;
type Org = { id: Id; title: string; children?: Org[]; expand?: boolean; selected?: boolean };
type PickerUser = { id: Id; loginId?: string; realName?: string | null; username?: string; phone?: string; email?: string };

const props = defineProps<{ apiRoot?: string; multiple?: boolean }>();
const selection = defineModel<Id | Id[] | null>();
const emit = defineEmits<{ select: [user: PickerUser] }>();
const apiRoot = (props.apiRoot ?? window.config?.iamApi ?? '/iam_admin_api').replace(/\/$/, '');
const orgs = ref<Org[]>([]);
const orgId = ref<Id | null>(null);
const orgLoading = ref(false);
const orgError = ref('');
const searchText = ref('');
let keyword = '';
const users = ref<PickerUser[]>([]);
const page = ref(1);
const pageSize = 9;
const total = ref(0);
const loading = ref(false);
const error = ref('');
let requestId = 0;

const userColumns = [
  { title: '账号', key: 'loginId', minWidth: 110, tooltip: true },
  { title: '用户名', key: 'username', minWidth: 100, tooltip: true },
  { title: '真实姓名', key: 'realName', minWidth: 100, tooltip: true },
  { title: '手机', key: 'phone', minWidth: 125 },
  { title: '邮箱', key: 'email', minWidth: 150, tooltip: true },
];
const columns = computed(() => props.multiple
  ? [{ type: 'selection', width: 55, align: 'center' }, ...userColumns]
  : [...userColumns, { title: '操作', slot: 'action', align: 'center', width: 90, fixed: 'right' }]);

const selectedIds = computed(() => Array.isArray(selection.value) ? selection.value : []);
const tableRows = computed(() => {
  if (!props.multiple) return users.value;
  const checked = new Set(selectedIds.value.map(String));
  return users.value.map(user => ({ ...user, _checked: checked.has(String(user.id)) }));
});

function updateSelection(rows: PickerUser[]): void {
  if (!props.multiple) return;
  // Table 只返回当前页的勾选项，其他页和其他搜索条件下的选择需要保留。
  const ids = new Map(selectedIds.value.map(id => [String(id), id]));
  const checked = new Set(rows.map(row => String(row.id)));
  for (const { id } of users.value) {
    if (checked.has(String(id))) ids.set(String(id), id);
    else ids.delete(String(id));
  }
  selection.value = [...ids.values()];
}

function toTree(nodes: Org[]): Org[] {
  return nodes.map(({ id, title, children, expand }) => ({
    id, title, expand: expand ?? true,
    ...(children?.length ? { children: toTree(children) } : {}),
  }));
}

async function loadOrgs(): Promise<void> {
  orgLoading.value = true;
  orgError.value = '';
  try {
    await XhrFetch.get(apiRoot + '/admin/org/list/-1', result => {
      if (result.status && (result.data == null || Array.isArray(result.data)))
        orgs.value = toTree(result.data ?? []);
      else
        orgError.value = result.message || '获取组织失败';
    });
  } finally {
    orgLoading.value = false;
  }
}

function selectOrg(nodes: Org[]): void {
  orgId.value = nodes[0]?.id ?? null;
  void loadUsers(1);
}

function showAll(): void {
  orgs.value = toTree(orgs.value);
  selectOrg([]);
}

function search(value: string): void {
  keyword = value.trim();
  searchText.value = keyword;
  void loadUsers(1);
}

async function loadUsers(nextPage: number): Promise<void> {
  const current = ++requestId;
  const params = new URLSearchParams({ pageNo: String(nextPage), pageSize: String(pageSize) });
  if (orgId.value !== null) params.set('q_org_id', String(orgId.value));
  if (keyword) params.set('keyword', keyword);

  page.value = nextPage;
  if (nextPage === 1) total.value = 0;
  loading.value = true;
  users.value = [];
  error.value = '';
  try {
    await XhrFetch.get(apiRoot + '/common_api/user/page_no?' + params, result => {
      if (current !== requestId) return;
      if (!result.status || !Array.isArray(result.data?.list)) {
        error.value = result.message || '获取用户失败';
        return;
      }
      users.value = result.data.list.map(({ id, loginId, login_id, realName, real_name, username, phone, email }) =>
        ({ id, loginId: loginId ?? login_id, realName: realName ?? real_name, username, phone, email }));
      total.value = result.data.totalCount ?? 0;
    });
  } finally {
    if (current === requestId) loading.value = false;
  }
}

function selectUser({ id, loginId, realName, username, phone, email }: PickerUser): void {
  selection.value = id;
  emit('select', { id, loginId, realName, username, phone, email });
}

onMounted(() => {
  void loadOrgs();
  void loadUsers(1);
});
</script>

<style scoped>
.user-picker { container-type: inline-size; }
.search { max-width: 420px; margin-bottom: 16px; }
.layout { display: grid; grid-template-columns: minmax(180px, 23%) minmax(0, 1fr); gap: 16px; }
aside { border: 1px solid #dcdee2; border-radius: 4px; padding: 10px; overflow: auto; max-height: 480px; }
.all { display: block; width: 100%; text-align: left; border: 0; border-radius: 4px; padding: 8px; background: transparent; cursor: pointer; }
.all.active, .all:hover { color: #2d8cf0; background: #ecf5ff; }
.pages { margin-top: 16px; text-align: right; }
@container (max-width: 640px) {
  .layout { grid-template-columns: minmax(0, 1fr); }
  aside { max-height: 160px; }
}
</style>
