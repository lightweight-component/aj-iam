<template>
  <div style="width: 70%">
    <div>
      <span class="btns">
        <Button type="primary" icon="ios-add" @click="createTopRoleNode">创建顶级组织</Button>
        <Button type="info" icon="ios-refresh" @click="refreshList">刷新</Button>
      </span>
    </div>
    <h3>组织机构管理</h3>

    <div class="tree">
      <Tree :data="roleTreeData" @on-select-change="onTreeNodeClk" @on-contextmenu="handleContextMenu">
        <template #contextMenu>
          <DropdownItem @click="editRole" style="color: cornflowerblue">▶ 编辑组织</DropdownItem>
          <DropdownItem @click="addSubNode" style="color: green">+ 添加子节点</DropdownItem>
          <DropdownItem @click="delRole" style="color: #ed4014">✖ 删除组织</DropdownItem>
        </template>
      </Tree>
    </div>

    <Modal v-model="isShisShowRoleEditForm" :title="'组织' + (!roleForm.isCreate ? ' #' + currentRole.id : '')">
      <Form v-if="isShisShowRoleEditForm" ref="orgForm" :model="currentRole" :rules="orgRules" :label-width="100" style="margin-right: 10%; margin-left: 3%">
        <FormItem label="组织名称" prop="name">
          <Input v-model="currentRole.name" placeholder="组织名称"></Input>
        </FormItem>
        <FormItem label="组织说明">
          <Input type="textarea" :rows="4" v-model="currentRole.content" placeholder="组织说明"></Input>
        </FormItem>
        <FormItem label="组织状态">
          <label>
            <input type="radio" v-model="currentRole.stat" value="0" />
            启用
          </label>
          &nbsp;
          <label>
            <input type="radio" v-model="currentRole.stat" value="2" />
            禁用
          </label>
        </FormItem>
        <FormItem v-if="!roleForm.isCreate" style="color: gray">
          <div>创建于 {{ formatRoleDate(currentRole.createDate) }}</div>
          <div>修改于 {{ formatRoleDate(currentRole.updateDate) }}</div>
        </FormItem>
      </Form>
      <template #footer>
        <Button @click="isShisShowRoleEditForm = false">取消</Button>
        <Button type="primary" @click="saveRole">确定</Button>
      </template>
    </Modal>
  </div>
</template>

<script lang="ts">
import { h } from 'vue';
import { XhrFetch } from '../../common/http';
import { copyWriteFields, dateFormat } from '../../common/utils';

type OrganizationForm = {
  id?: number;
  name?: string;
  content?: string;
  stat?: number | string;
  createDate?: string;
  updateDate?: string;
};

type ContextData = {
  id?: number;
  parentId?: number;
  title?: string;
};

export default {
  props: {
    apiRoot: { type: String, default: () => window.config?.iamApi ?? '/iam_admin_api' },
  },
  emits: ['select-change'],
  data() {
    return {
      orgApi: this.apiRoot.replace(/\/$/, '') + '/admin/org',
      isShisShowRoleEditForm: false,
      orgRules: {
        name: [{ required: true, whitespace: true, message: '请输入组织名称', trigger: 'blur' }],
      },
      contextData: {} as ContextData,
      roleTreeData: [] as ContextData[],
      // 当前组织
      currentRole: {
        name: '',
      } as OrganizationForm,
      roleForm: {
        isTop: false,
        isCreate: false,
      },
    };
  },
  mounted(): void {
    this.refreshList();
  },
  methods: {
    formatRoleDate(value?: string | number | null): string {
      return value == null ? '—' : dateFormat(value, 'yyyy-MM-dd hh:mm');
    },
    handleContextMenu(data: ContextData): void {
      this.contextData = data;
    },
    editRole(): void {
      const node = this.contextData;
      const { id } = node;

      if (id == null || id <= 0) {
        this.$Message.warning('请选择要编辑的组织');
        return;
      }

      XhrFetch.get(`${this.orgApi}/${id}`, (j: ApiResponseResult) => {
        if (this.contextData !== node) return;

        const role = j?.data as OrganizationForm | null | undefined;
        if (!j?.status || role?.id == null || String(role.id) !== String(id)) {
          this.$Message.warning(j?.status ? '未找到该组织的详情，请刷新组织列表后重试' : j?.message || '获取组织详情失败');
          return;
        }

        this.currentRole = role;
        this.roleForm.isCreate = false;
        this.roleForm.isTop = node.parentId == -1;
        this.isShisShowRoleEditForm = true;
      });
    },
    createTopRoleNode(): void {
      this.roleForm.isTop = true;
      this.roleForm.isCreate = true;
      this.contextData = { id: -1 };
      this.currentRole = {} as OrganizationForm;
      this.isShisShowRoleEditForm = true;
    },
    delRole(): void {
      const { id, title } = this.contextData;
      if (id == null) return;

      this.$Modal.confirm({
        title: '删除组织',
        render: () => h('p', ['确定删除「', title, '」这个节点吗？', h('br'), '注意：该节点下所有的子节点也会一并被删除！']),
        onOk: () => {
          XhrFetch.del(`${this.orgApi}/${id}`, (j: ApiResponseResult) => {
            if (j.status) {
              this.$Message.success('删除成功');
              this.refreshList();
            } else this.$Message.warning(j.message || '获取数据失败');
          });
        },
      });
    },
    addSubNode(): void {
      this.roleForm.isTop = false;
      this.roleForm.isCreate = true;
      this.currentRole = {} as OrganizationForm;
      this.isShisShowRoleEditForm = true;
    },
    refreshList(): void {
      XhrFetch.get(`${this.orgApi}/list/-1`, (j: ApiResponseResult) => {
        if (j.status) this.roleTreeData = j.data as ContextData[];
        else this.$Message.warning(j.message || '获取数据失败');
      });
    },

    async saveRole(): Promise<void> {
      const form = this.$refs.orgForm as { validate(): Promise<boolean> };
      if (!(await form.validate())) return;

      this.isShisShowRoleEditForm = false;
      const data = copyWriteFields(this.currentRole);

      if (this.roleForm.isCreate) {
        data.parentId = this.contextData.id;
        XhrFetch.post(this.orgApi, data, (j: ApiResponseResult) => {
          if (j.status) {
            this.$Message.success('创建成功');
            this.refreshList();
          }
        });
      } else {
        XhrFetch.put(`${this.orgApi}/${this.currentRole.id}`, data, (j: ApiResponseResult) => {
          if (j.status) {
            this.$Message.success('修改成功');
            this.refreshList();
          }
        });
      }
    },
    onTreeNodeClk(_selected: ContextData[], node: ContextData): void {
      this.currentRole = { name: node.title, id: node.id };
      this.$emit('select-change', this.currentRole);
    },
  },
};
</script>

<style lang="less" scoped>
h3 {
  margin-top: 15px;
}

.btns {
  float: right;
  margin-right: 10%;
  margin-top: 10px;

  .ivu-btn {
    margin-left: 10px;
  }
}

.tree {
  border: 1px solid lightgray;
  margin: 40px 0 0 0;
  border-radius: 3px;
  width: 90%;
  padding: 5px;
  min-height: 550px;
}
</style>
