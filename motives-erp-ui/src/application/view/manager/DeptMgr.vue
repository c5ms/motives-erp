<template>
  <app-page class="dept-mgr">
    <div class="flex h-full space-x-2">
      <app-panel :icon="Folder" class="w-72 dept-panel" title="组织架构">
        <template #buttons>
          <el-button :icon="Refresh" :loading="isSyncing" type="primary" @click="handleSyncDepartments">同步</el-button>
        </template>
        <div class="dept-tree-container">
          <el-tree ref="deptTreeRef" :data="deptTree" :default-expanded-keys="defaultExpandedKeys" :expand-on-click-node="false" highlight-current node-key="id" @current-change="handleSelectDept" />
        </div>
      </app-panel>

      <div class="grow">
        <el-empty v-if="!selectedDept" description="请选择部门以查看用户" />
        <app-grid-view v-if="selectedDept" :grid="userGrid" pagination show-query-form @query="queryUser">
          <template #form>
            <app-grid-param label="姓名">
              <el-input v-model="userGridQuery.query.name" clearable>
                <template #prepend>包含</template>
              </el-input>
            </app-grid-param>
          </template>

          <template #title>
            <div class="flex items-center gap-2">
              <span>{{ selectedDept?.name }}</span>
              <el-button :icon="Refresh" :loading="isSyncingUsers" type="success" @click="handleSyncUsersByDept">按部门同步</el-button>
            </div>
          </template>

          <template #buttons>
            <el-button :icon="Search" type="primary" @click="queryUser()">查询</el-button>
            <el-button :icon="RefreshLeft" type="primary" @click="queryUser(true)">重置</el-button>
          </template>

          <template #data>
            <el-table :data="userGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
              <el-table-column align="right" label="ID" prop="id" width="60" />
              <el-table-column v-slot="{ row }" align="center" label="头像" width="80">
                <el-avatar v-if="row.avatar" :size="40" :src="row.avatar">
                  <template #error>
                    <div class="flex items-center justify-center w-full h-full bg-gray-200">
                      <span class="text-gray-500 text-sm">{{ row.name?.charAt(0) || '?' }}</span>
                    </div>
                  </template>
                </el-avatar>
                <el-avatar v-else :size="40">
                  <span class="text-gray-500">{{ row.name?.charAt(0) || '?' }}</span>
                </el-avatar>
              </el-table-column>
              <el-table-column align="left" label="用户ID" prop="userId" width="150" />
              <el-table-column :formatter="appGridFormatter.link(handleEdit)" align="left" label="姓名" prop="name" width="100" />
              <el-table-column align="left" label="工号" prop="jobNumber" width="150" />
              <el-table-column align="left" label="邮箱" prop="email" width="180" />
              <el-table-column align="left" label="手机" prop="mobile" width="130" />
              <el-table-column align="left" label="部门" prop="departmentName" width="160" />
              <el-table-column align="left" label="职位" prop="position" width="140" />
              <el-table-column v-slot="{ row }" align="center" label="状态" width="80">
                <app-tag v-if="row.active" type="success">启用</app-tag>
                <app-tag v-else type="warning">禁用</app-tag>
              </el-table-column>
              <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" align="center" label="入职日期" prop="hiredDate" width="130" />
              <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_datetime)" align="center" label="最后登录" prop="lastLoginTime" width="150" />
              <el-table-column v-slot="{ row }" align="center" fixed="right" label="操作" width="130">
                <el-button :icon="Refresh" type="success" @click="handleSync(row)" />
              </el-table-column>
            </el-table>
          </template>
        </app-grid-view>
      </div>
    </div>

    <app-editor-window :editor="userEditor" height="60em" title="用户详情" width="60em">
      <app-editor-view :editor="userEditor" show-logs>
        <div class="p-6 space-y-4">
          <el-descriptions :column="2" border title="基本信息">
            <el-descriptions-item label="头像" label-width="6em">
              <el-avatar :size="40" :src="userEditor.data.avatar">
                <span class="text-gray-500 text-sm">{{ userEditor.data.name?.charAt(0) || '?' }}</span>
              </el-avatar>
            </el-descriptions-item>
            <el-descriptions-item label="用户ID" label-width="6em">
              {{ userEditor.data.userId || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="姓名" label-width="6em">
              {{ userEditor.data.name || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="工号" label-width="6em">
              {{ userEditor.data.jobNumber || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱" label-width="6em">
              {{ userEditor.data.email || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="座机" label-width="6em">
              {{ (userEditor.data as any).telephone || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="小号" label-width="6em">
              {{ (userEditor.data as any).alias || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="状态" label-width="6em">
              <app-tag v-if="userEditor.data.active" type="success">启用</app-tag>
              <app-tag v-else type="warning">禁用</app-tag>
            </el-descriptions-item>
            <el-descriptions-item label="入职日期" label-width="8em">
              {{ userEditor.data.hiredDate ? new Date(userEditor.data.hiredDate).toLocaleDateString('zh-CN') : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="司龄" label-width="8em">
              {{ (userEditor.data as any).companyAge ? (userEditor.data as any).companyAge + '年' : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="最后登录" label-width="8em">
              {{ userEditor.data.lastLoginTime ? new Date(userEditor.data.lastLoginTime).toLocaleString('zh-CN') : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="部门" label-width="6em">
              {{ (userEditor.data as any).departmentName || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="职位" label-width="6em">
              {{ (userEditor.data as any).position || '-' }}
            </el-descriptions-item>
          </el-descriptions>

          <el-descriptions :column="2" border title="部门层级信息">
            <el-descriptions-item label="1级部门" label-width="8em">
              {{ (userEditor.data as any).level1Dept || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="2级部门" label-width="8em">
              {{ (userEditor.data as any).level2Dept || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="3级部门" label-width="8em">
              {{ (userEditor.data as any).level3Dept || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="部门主管" label-width="8em">
              {{ (userEditor.data as any).deptManager || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="直属主管" label-width="8em">
              {{ (userEditor.data as any).directSupervisor || '-' }}
            </el-descriptions-item>
          </el-descriptions>

          <app-panel title="角色授权" :icon="Document">
            <template #buttons>
              <template v-if="!rolesEditing">
                <el-button size="small" type="primary" @click="startEditRoles" :icon="Edit">授权</el-button>
              </template>
              <template v-else>
                <el-button :icon="Check" :loading="savingRoles" size="small" type="primary" @click="saveUserRoles">保存</el-button>
                <el-button size="small" @click="cancelEditRoles">取消</el-button>
              </template>
            </template>
            <div class="role-checkbox-list">
              <el-checkbox-group v-model="userEditor.data.roleIds" :disabled="!rolesEditing">
                <el-checkbox v-for="r in roleList" :key="r.id" :label="r.id" class="role-checkbox-item">
                  {{ r.name }}
                </el-checkbox>
              </el-checkbox-group>
            </div>
          </app-panel>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { nextTick, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Document, Edit, Folder, Refresh, RefreshLeft, Search } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppTag from '@/framework/component/AppTag.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import { SystemConsts } from '@/application/common/SystemConsts';
import type { DingDeptDto } from '@/application/model/dto/DingDeptDto';
import type { DingUserDto } from '@/application/model/dto/DingUserDto';
import type { DingUserQuery } from '@/application/model/query/DingUserQuery';
import type { RoleDto } from '@/application/model/dto/RoleDto.ts';
import dingDeptApi from '@/application/api/dingDeptApi.ts';
import dingUserApi from '@/application/api/dingUserApi.ts';
import roleApi from '@/application/api/roleApi.ts';
import Notifier from '@/framework/util/Notifier.ts';

declare interface DeptTreeNode {
  id: number;
  label: string;
  deptId?: number;
  dept?: DingDeptDto;
  children?: DeptTreeNode[];
}

const selectedDept = ref<DingDeptDto>();
const deptTree = ref<DeptTreeNode[]>([]);
const defaultExpandedKeys = ref<number[]>([]);
const deptTreeRef = useTemplateRef<any>('deptTreeRef');
const isSyncing = ref(false);
const isSyncingUsers = ref(false);
const userEditor = useDataEditor<DingUserDto>();
const userGridQuery = useDataGridParams<DingUserQuery>({});
const userGrid = useDataGrid<DingUserDto>();
const roleList = ref<RoleDto[]>([]);
const savingRoles = ref(false);
const rolesEditing = ref(false);
const roleIdsSnapshot = ref<number[]>([]);

function roleNameById(id: number) {
  return roleList.value.find(r => r.id === id)?.name ?? id;
}

function startEditRoles() {
  roleIdsSnapshot.value = [...(userEditor.data.roleIds ?? [])];
  rolesEditing.value = true;
}

function cancelEditRoles() {
  userEditor.data.roleIds = [...roleIdsSnapshot.value];
  rolesEditing.value = false;
}

const findNodeByDeptId = (nodes: DeptTreeNode[], deptId: number): DeptTreeNode | null => {
  for (const node of nodes) {
    if (node.deptId === deptId) {
      return node;
    }
    if (node.children) {
      const found = findNodeByDeptId(node.children, deptId);
      if (found) {
        return found;
      }
    }
  }
  return null;
};

const convertToTreeNode = (dept: DingDeptDto): DeptTreeNode => {
  const node: DeptTreeNode = {
    id: dept.id!,
    label: dept.name || '',
    deptId: dept.deptId,
    dept: dept,
    children: dept.children && dept.children.length > 0 ? dept.children.map(child => convertToTreeNode(child)) : undefined,
  };
  return node;
};

const loadDeptTree = async () => {
  try {
    const depts = await dingDeptApi.list();
    deptTree.value = depts.map(dept => convertToTreeNode(dept));
    defaultExpandedKeys.value = deptTree.value.map(node => node.id);

    await nextTick();
    const rootNode = findNodeByDeptId(deptTree.value, 1);
    if (rootNode && deptTreeRef.value) {
      deptTreeRef.value.setCurrentKey(rootNode.id);
      handleSelectDept(rootNode);
    }
  } catch (e) {
    console.error('加载部门列表失败', e);
  }
};

const handleSelectDept = (node: DeptTreeNode) => {
  if (node && node.dept) {
    selectedDept.value = node.dept;
    if (node.deptId === 1) {
      userGridQuery.query.deptId = undefined;
    } else {
      userGridQuery.query.deptId = node.deptId;
    }
    queryUser();
  }
};

const queryUser = async (reset: boolean = false) => {
  if (!selectedDept.value) {
    return;
  }
  try {
    reset && userGridQuery.reset();
    if (selectedDept.value.deptId === 1) {
      userGridQuery.query.deptId = undefined;
    } else if (selectedDept.value.deptId) {
      userGridQuery.query.deptId = selectedDept.value.deptId;
    } else {
      userGridQuery.query.deptId = undefined;
    }
    userGrid.startLoading();
    const result = await dingUserApi.query(userGridQuery.query, userGrid.pagination);
    userGrid.updatePage(result);
  } finally {
    userGrid.finishLoading();
  }
};

const handleEdit = async (user: DingUserDto) => {
  userEditor.open();
  try {
    const detail = await dingUserApi.getById(user.id!);
    if (!detail) {
      userEditor.close();
      return;
    }
    userEditor.edit({ ...detail, roleIds: detail.roleIds ?? [] });
    roleIdsSnapshot.value = [...(detail.roleIds ?? [])];
    rolesEditing.value = false;
  } catch (e) {
    userEditor.addError(e as Error);
    userEditor.close();
  }
};

const saveUserRoles = async () => {
  const data = userEditor.data;
  if (data.id == null) return;
  savingRoles.value = true;
  try {
    await dingUserApi.saveUserRoles(data.id, data.roleIds ?? []);
    Notifier.messageSuccess('角色已保存');
    const detail = await dingUserApi.getById(data.id);
    userEditor.merge({ ...detail, roleIds: detail.roleIds ?? [] });
    roleIdsSnapshot.value = [...(detail.roleIds ?? [])];
    rolesEditing.value = false;
  } catch (e) {
    userEditor.addError(e as Error);
  } finally {
    savingRoles.value = false;
  }
};

const handleSync = async (user: DingUserDto) => {
  if (!user.userId) {
    Notifier.messageError('用户ID不能为空');
    return;
  }
  try {
    await dingUserApi.syncByUserId(user.userId);
    Notifier.messageSuccess('用户同步成功');
    await queryUser();
  } catch (error) {
    Notifier.messageError('用户同步失败');
  }
};

const handleSyncUsersByDept = async () => {
  if (!selectedDept.value?.deptId) {
    Notifier.messageError('请先选择部门');
    return;
  }
  try {
    isSyncingUsers.value = true;
    await Notifier.messageConfirm('确定要按当前部门同步钉钉用户吗？');
    await dingUserApi.syncByDeptId(selectedDept.value.deptId);
    Notifier.messageSuccess('用户同步成功');
    await queryUser();
  } catch (error) {
    console.error('同步钉钉用户失败', error);
  } finally {
    isSyncingUsers.value = false;
  }
};

const handleSyncDepartments = async () => {
  try {
    isSyncing.value = true;
    await Notifier.messageConfirm('确定要同步钉钉组织架构吗？');
    const count = await dingDeptApi.sync();
    Notifier.messageSuccess(`成功同步 ${count} 个部门`);
    await loadDeptTree();
    if (selectedDept.value?.deptId === 1) {
      const rootNode = findNodeByDeptId(deptTree.value, 1);
      if (rootNode && deptTreeRef.value) {
        await nextTick();
        deptTreeRef.value.setCurrentKey(rootNode.id);
        handleSelectDept(rootNode);
      }
    }
  } catch (error) {
    console.error('同步部门失败', error);
  } finally {
    isSyncing.value = false;
  }
};

onMounted(async () => {
  roleList.value = (await roleApi.list()) ?? [];
  await loadDeptTree();
});
</script>
