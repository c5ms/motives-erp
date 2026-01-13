<template>
  <app-page class="dept-mgr">
    <div class="flex h-full space-x-2">
      <app-panel :icon="Folder" class="w-72 dept-panel" title="组织架构">
        <template #buttons>
          <el-button :icon="Refresh" :loading="isSyncing" type="primary" @click="handleSyncDepartments">同步</el-button>
        </template>
        <div class="dept-tree-container">
          <el-tree ref="deptTreeRef" :data="deptTree" :expand-on-click-node="false" :default-expanded-keys="defaultExpandedKeys" node-key="id" highlight-current @current-change="handleSelectDept"/>
        </div>
      </app-panel>

      <div class="grow">
        <el-empty v-if="!selectedDept" description="请选择部门以查看用户"/>
        <app-grid-view v-if="selectedDept" :grid="userGrid" pagination query-form-label-width="4em" show-query-form @query="queryUser">
          <template #form>
            <app-grid-params-field label="姓名">
              <el-input v-model="userGridQuery.query.name" clearable>
                <template #prepend>包含</template>
              </el-input>
            </app-grid-params-field>
          </template>

          <template #title>
            <span>{{ selectedDept?.name }}</span>
          </template>

          <template #buttons>
            <el-button :icon="Search" type="primary" @click="queryUser()">查询</el-button>
            <el-button :icon="Undo" type="primary" @click="queryUser(true)">重置</el-button>
          </template>

          <template #data>
            <el-table :data="userGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
              <el-table-column align="right" label="ID" prop="id" width="60"/>
              <el-table-column v-slot="{row}" align="center" label="头像" width="80">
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
              <el-table-column align="left" label="用户ID" prop="userId" width="150"/>
              <el-table-column :formatter="appGridFormatter.link(handleEdit)" align="left" label="姓名" prop="name" width="100"/>
              <el-table-column align="left" label="工号" prop="jobNumber" width="150"/>
              <el-table-column align="left" label="邮箱" prop="email" width="180"/>
              <el-table-column align="left" label="手机" prop="mobile" width="120"/>
              <el-table-column align="left" label="座机" prop="telephone" width="120"/>
              <el-table-column align="left" label="1级部门" prop="level1Dept" width="120"/>
              <el-table-column align="left" label="2级部门" prop="level2Dept" width="120"/>
              <el-table-column align="left" label="3级部门" prop="level3Dept" width="120"/>
              <el-table-column align="left" label="部门主管" prop="deptManager" width="100"/>
              <el-table-column align="left" label="直属主管" prop="directSupervisor" width="100"/>
              <el-table-column align="left" label="职位" prop="position" width="120"/>
              <el-table-column align="left" label="办公地点" prop="officeLocation" width="150"/>
              <el-table-column align="center" label="司龄" prop="companyAge" width="80"/>
              <el-table-column align="left" label="小号" prop="alias" width="100"/>
              <el-table-column v-slot="{row}" align="center" label="状态" width="80">
                <app-tag v-if="row.active" type="success">启用</app-tag>
                <app-tag v-else type="warning">禁用</app-tag>
              </el-table-column>
              <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="入职日期" prop="hiredDate" width="120"/>
              <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" align="center" label="最后登录" prop="lastLoginTime" width="150"/>
            </el-table>
          </template>
        </app-grid-view>
      </div>
    </div>

    <app-editor-window :editor="userEditor" height="60em" title="用户详情" width="60em">
      <app-editor-view :editor="userEditor" show-logs>
        <div class="p-6 space-y-4">
          <div class="flex justify-center mb-4">
            <el-avatar v-if="userEditor.data.avatar" :size="80" :src="userEditor.data.avatar">
              <template #error>
                <div class="flex items-center justify-center w-full h-full bg-gray-200">
                  <span class="text-gray-500 text-2xl">{{ userEditor.data.name?.charAt(0) || '?' }}</span>
                </div>
              </template>
            </el-avatar>
            <el-avatar v-else :size="80">
              <span class="text-gray-500 text-2xl">{{ userEditor.data.name?.charAt(0) || '?' }}</span>
            </el-avatar>
          </div>

          <el-descriptions :column="2" border title="基本信息">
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
            <el-descriptions-item label="手机" label-width="6em">
              {{ userEditor.data.mobile || '-' }}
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
            <el-descriptions-item label="直属主管ID" label-width="8em">
              {{ (userEditor.data as any).directSupervisorId || '-' }}
            </el-descriptions-item>
          </el-descriptions>

          <el-descriptions :column="2" border title="职位和办公信息">
            <el-descriptions-item label="职位" label-width="6em">
              {{ (userEditor.data as any).position || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="办公地点" label-width="8em">
              {{ (userEditor.data as any).officeLocation || '-' }}
            </el-descriptions-item>
            <el-descriptions-item :span="2" label="备注" label-width="6em">
              {{ (userEditor.data as any).remark || '-' }}
            </el-descriptions-item>
          </el-descriptions>


          <el-descriptions v-if="userEditor.data.roles && userEditor.data.roles.length > 0" :column="1" border title="角色信息">
            <el-descriptions-item label="角色列表" label-width="8em">
              <div class="flex flex-wrap gap-1">
                <el-tag v-for="role in userEditor.data.roles" :key="role" type="info">
                  {{ role }}
                </el-tag>
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import {nextTick, onMounted, ref, useTemplateRef} from "vue";
import {Folder, Refresh, Search, Undo} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppTag from "@/framework/component/AppTag.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemFormats} from "@/application/common/const.ts";
import type {DingDeptDto} from "@/application/model/dto/DingDeptDto";
import type {DingUserDto} from "@/application/model/dto/DingUserDto";
import type {DingUserQuery} from "@/application/model/query/DingUserQuery";
import dingDeptApi from "@/application/api/dingDeptApi.ts";
import dingUserApi from "@/application/api/dingUserApi.ts";
import Notifier from "@/framework/util/Notifier.ts";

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
const userEditor = useDataEditor<DingUserDto>();
const userGridQuery = useDataGridParams<DingUserQuery>({});
const userGrid = useDataGrid<DingUserDto>();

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
    children: dept.children && dept.children.length > 0 
      ? dept.children.map(child => convertToTreeNode(child))
      : undefined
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

const handleEdit = (user: DingUserDto) => {
  userEditor.edit(user);
};

const handleSyncDepartments = async () => {
  try {
    isSyncing.value = true;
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
    Notifier.messageError('同步部门失败');
  } finally {
    isSyncing.value = false;
  }
};

onMounted(async () => {
  await loadDeptTree();
});
</script>

<style scoped>
.dept-panel :deep(.app-panel-body) {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 0;
}

.dept-tree-container {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  min-height: 0;
}

.dept-tree-container::-webkit-scrollbar {
  width: 6px;
}

.dept-tree-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.dept-tree-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.dept-tree-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}
</style>

