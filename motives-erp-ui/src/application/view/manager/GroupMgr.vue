<template>
  <app-page>
    <app-grid-view :grid="groupGrid" pagination query-form-label-width="5em" show-query-form use-auto-height @query="queryGroup">
      <template #form>
        <app-grid-param label="组名称">
          <el-input v-model="groupGridParams.query.name" clearable placeholder="包含">
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="是否启用">
          <el-select v-model="groupGridParams.query.active" clearable placeholder="全部">
            <el-option :value="true" label="启用" />
            <el-option :value="false" label="禁用" />
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryGroup()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryGroup(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="groupGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="right" width="70" />
          <el-table-column label="组编号" prop="deptCode" width="120" />
          <el-table-column label="组名称" prop="name" width="150" :formatter="appGridFormatter.link(handleEdit)" />
          <el-table-column label="钉钉部门" prop="dingDept.name" min-width="150" />
          <el-table-column label="组类型" prop="type" width="100">
            <template #default="{ row }">
              {{ row.type === 'FUNCTIONAL' ? '职能组' : '业务组' }}
            </template>
          </el-table-column>
          <el-table-column label="是否启用" prop="active" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="row.active ? 'success' : 'info'">{{ row.active ? '启用' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" fixed="right" width="160">
            <template #default="{ row }">
              <el-button :icon="User" @click="handleManageUsers(row)">管理用户</el-button>
              <el-button :icon="Delete" @click="deleteGroup(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="groupEditor" height="500px" title="用户组" width="600px">
      <app-editor-view :editor="groupEditor" show-logs @save="saveGroup">
        <template #buttons>
          <el-button :icon="Check" :loading="groupEditor.isLoading" @click="saveGroup">保存</el-button>
          <el-button :disabled="!groupEditor.data?.id" :icon="Delete" :loading="groupEditor.isLoading" @click="deleteGroup(groupEditor.data)">删除</el-button>
        </template>
        <template #default>
          <div class="p-4 space-y-4">
            <el-form ref="groupFormRef" :model="groupEditor.data" label-width="6em" @submit.prevent>
              <el-form-item label="组编号" prop="deptCode" :rules="[{ required: true, message: '组编号必填' }]">
                <el-input v-model.trim="groupEditor.data.deptCode" clearable maxlength="50" placeholder="组编号" />
              </el-form-item>
              <el-form-item label="组名称" prop="name" :rules="[{ required: true, message: '组名称必填' }]">
                <el-input v-model.trim="groupEditor.data.name" clearable maxlength="100" placeholder="组名称" />
              </el-form-item>
              <el-form-item label="钉钉部门" prop="dingDeptId">
                <DingDeptSelect
                  v-model="groupEditor.data.dingDeptId"
                  clearable
                  placeholder="选择钉钉部门"
                  @select="handleDingDeptSelect"
                />
              </el-form-item>
              <el-form-item label="组类型" prop="type" :rules="[{ required: true, message: '组类型必填' }]">
                <el-select v-model="groupEditor.data.type" placeholder="选择组类型">
                  <el-option value="FUNCTIONAL" label="职能组" />
                  <el-option value="BUSINESS" label="业务组" />
                </el-select>
              </el-form-item>
              <el-form-item label="是否启用" prop="active">
                <el-switch v-model="groupEditor.data.active" />
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>

    <el-dialog v-model="userManageVisible" title="管理组用户" width="700px">
      <div class="size-full flex flex-col" style="height: 400px">
        <div class="mb-4 flex gap-2">
          <DingUserSelectV2
            v-model="selectedUserId"
            placeholder="搜索用户"
            style="width: 300px"
            @select="handleUserSelect"
          />
          <el-button :disabled="!selectedUserId" :loading="addingUser" type="primary" @click="handleAddUser">添加用户</el-button>
        </div>
        <el-table v-loading="userTableLoading" :data="groupUsers" border height="100%">
          <el-table-column label="工号" prop="jobNumber" width="100" />
          <el-table-column label="姓名" prop="name" width="120" />
          <el-table-column label="部门" prop="departmentName" min-width="150" />
          <el-table-column label="操作" align="center" width="80">
            <template #default="{ row }">
              <el-button :loading="row.removing" type="danger" @click="handleRemoveUser(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef } from 'vue';
import { Check, Delete, Plus, RefreshLeft, Search, User } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import Notifier from '@/framework/util/Notifier.ts';
import groupApi from '@/application/api/groupApi.ts';
import type { GroupDto } from '@/application/model/dto/GroupDto.ts';
import type { GroupQuery } from '@/application/model/query/GroupQuery.ts';
import type { GroupUserDto } from '@/application/model/dto/GroupUserDto.ts';
import DingDeptSelect from '@/application/view/support/select/DingDeptSelect.vue';
import DingUserSelectV2 from '@/application/view/support/select/DingUserSelectV2.vue';
import type { DingDeptDto } from '@/application/model/dto/DingDeptDto.ts';
import type { DingUserDto } from '@/application/model/dto/DingUserDto.ts';

const groupFormRef = useTemplateRef<FormInstance>('groupFormRef');
const groupEditor = useDataEditor<GroupDto>();
const groupGrid = useDataGrid<GroupDto>();
const groupGridParams = useDataGridParams<GroupQuery>({});

const queryGroup = async (reset = false) => {
  try {
    if (reset) groupGridParams.reset();
    groupGrid.startLoading();
    const result = await groupApi.query(groupGridParams.query, groupGrid.pagination);
    groupGrid.updatePage(result);
  } finally {
    groupGrid.finishLoading();
  }
};

const handleCreate = () => {
  groupEditor.edit({ deptCode: '', name: '', active: true, type: 'FUNCTIONAL' });
};

const handleEdit = async (row: GroupDto) => {
  try {
    const detail = await groupApi.getById(row.id!);
    if (!detail) {
      groupEditor.addError(new Error('用户组不存在'));
      return;
    }
    groupEditor.edit({
      ...detail,
      type: detail.type || 'FUNCTIONAL',
    });
  } catch (e) {
    groupEditor.addError(e as Error);
  }
};

const handleDingDeptSelect = (dept: DingDeptDto | undefined) => {
  if (groupEditor.data) {
    groupEditor.data.dingDept = dept;
  }
};

const saveGroup = async () => {
  await groupFormRef.value?.validate();
  try {
    groupEditor.startWriting();
    const resp = await groupApi.save(groupEditor.data);
    groupEditor.merge(resp);
    groupEditor.addSuccess('已保存');
    await queryGroup();
  } catch (e) {
    groupEditor.addError(e as Error);
  } finally {
    groupEditor.finishWriting();
  }
};

const deleteGroup = async (row: GroupDto) => {
  await Notifier.messageConfirm('确定要删除该用户组吗？');
  try {
    groupEditor.startWriting();
    await groupApi.delete(row.id!);
    await queryGroup();
    groupEditor.addWarning('用户组已删除');
    groupEditor.close();
  } catch (e) {
    groupEditor.addError(e as Error);
  } finally {
    groupEditor.finishWriting();
  }
};

const userManageVisible = ref(false);
const userTableLoading = ref(false);
const groupUsers = ref<(GroupUserDto & { removing?: boolean })[]>([]);
const selectedUserId = ref<number | null>(null);
const selectedUser = ref<DingUserDto | null>(null);
const currentGroupId = ref<number | null>(null);
const addingUser = ref(false);

const handleManageUsers = async (row: GroupDto) => {
  currentGroupId.value = row.id!;
  userManageVisible.value = true;
  await loadGroupUsers();
};

const loadGroupUsers = async () => {
  if (!currentGroupId.value) return;
  try {
    userTableLoading.value = true;
    groupUsers.value = await groupApi.listUsers(currentGroupId.value);
  } finally {
    userTableLoading.value = false;
  }
};

const handleUserSelect = (user: DingUserDto | null) => {
  selectedUser.value = user;
};

const handleAddUser = async () => {
  if (!currentGroupId.value || !selectedUserId.value) return;
  try {
    addingUser.value = true;
    await groupApi.addUser(currentGroupId.value, selectedUserId.value);
    Notifier.messageSuccess('添加成功');
    selectedUserId.value = null;
    selectedUser.value = null;
    await loadGroupUsers();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    addingUser.value = false;
  }
};

const handleRemoveUser = async (row: GroupUserDto & { removing?: boolean }) => {
  if (!currentGroupId.value || !row.userId) return;
  await Notifier.messageConfirm(`确定要从组中移除用户【${row.name}】吗？`);
  try {
    row.removing = true;
    await groupApi.removeUser(currentGroupId.value, row.userId);
    Notifier.messageSuccess('移除成功');
    await loadGroupUsers();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    row.removing = false;
  }
};

onMounted(queryGroup);
</script>