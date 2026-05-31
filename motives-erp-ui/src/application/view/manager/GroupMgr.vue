<template>
  <app-page>
    <div class="flex h-full gap-2">
      <app-panel :icon="UserFilled" class="w-[420px]" title="用户组列表">
        <template #buttons>
          <el-button :icon="Plus" type="primary" size="small" @click="handleCreate">新建</el-button>
        </template>
        <el-table
          :data="groupGrid.rows"
          border
          height="100%"
          highlight-current-row
          row-key="id"
          @current-change="handleSelectGroup"
        >
          <el-table-column label="状态" width="70" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.active" type="success">启用</app-tag>
              <app-tag v-else type="danger">禁用</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="组名称" min-width="120">
            <template #default="{ row }">
              <el-link type="primary" @click="handleSelectGroup(row)">{{ row.name }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="70" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.type === 'FUNCTIONAL'" type="primary">职能</app-tag>
              <app-tag v-else type="success">业务</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="钉钉部门" min-width="120">
            <template #default="{ row }">
              <span v-if="row.dingDept?.name">{{ row.dingDept.name }}</span>
              <span v-else class="text-gray-400">—</span>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>

      <div class="grow flex flex-col gap-2">
        <el-empty v-if="!selectedGroup && !editingInfo" description="请选择用户组以查看详情" />

        <template v-if="selectedGroup || editingInfo">
          <app-panel :icon="Document" title="组基本信息">
            <template #buttons>
              <template v-if="!editingInfo">
                <el-button :icon="Edit" type="primary" size="small" @click="startEditInfo">编辑</el-button>
                <el-button :icon="Delete" type="danger" size="small" @click="handleDelete">删除</el-button>
              </template>
              <template v-else>
                <el-button :icon="Check" :loading="savingInfo" type="primary" size="small" @click="saveGroupInfo">保存</el-button>
                <el-button size="small" @click="cancelEditInfo">取消</el-button>
              </template>
            </template>

            <el-form ref="groupFormRef" :model="editingData" label-width="6em" :disabled="!editingInfo" @submit.prevent>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="组编号" prop="deptCode" :rules="[{ required: true, message: '组编号必填' }]">
                  <el-input v-model.trim="editingData.deptCode" clearable maxlength="50" placeholder="组编号" />
                </el-form-item>
                <el-form-item label="组名称" prop="name" :rules="[{ required: true, message: '组名称必填' }]">
                  <el-input v-model.trim="editingData.name" clearable maxlength="100" placeholder="组名称" />
                </el-form-item>
                <el-form-item label="钉钉部门" prop="dingDeptId">
                  <DingDeptSelect
                    v-model="editingData.dingDeptId"
                    clearable
                    placeholder="选择钉钉部门"
                    @select="handleDingDeptSelect"
                  />
                </el-form-item>
                <el-form-item label="组类型" prop="type" :rules="[{ required: true, message: '组类型必填' }]">
                  <app-dict-select v-model="editingData.type" :dictionary="SysDictionary.GroupType" placeholder="选择组类型" />
                </el-form-item>
                <el-form-item label="状态" prop="active">
                  <el-select v-model="editingData.active" placeholder="选择状态">
                    <el-option :value="true" label="启用" />
                    <el-option :value="false" label="禁用" />
                  </el-select>
                </el-form-item>
              </div>
            </el-form>
          </app-panel>

          <app-panel :icon="User" class="grow" title="组内用户">
            <template #buttons>
              <el-button :icon="Plus" type="primary" size="small" :disabled="!selectedGroup?.id" @click="handleAddUser">添加用户</el-button>
            </template>

<el-empty v-if="!selectedGroup?.id && editingInfo" description="保存组后可添加用户" />
            <el-table v-else v-loading="loadingUsers" :data="groupUsers" border height="100%">
              <el-table-column label="工号" prop="jobNumber" width="150" />
              <el-table-column label="姓名" prop="name" width="120" />
              <el-table-column label="手机" prop="mobile" width="130" />
              <el-table-column label="状态" width="80" align="center">
                <template #default="{ row }">
                  <app-tag v-if="row.active" type="success">启用</app-tag>
                  <app-tag v-else type="danger">禁用</app-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" align="center" width="80">
                <template #default="{ row }">
                  <el-button :loading="row.removing" type="danger" link @click="handleRemoveUser(row)">移除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </app-panel>
        </template>
      </div>
    </div>

    <el-dialog v-model="showAddUserDialog" append-to-body title="选择用户" width="1080px">
      <el-form inline style="margin-bottom: 16px">
        <el-form-item label="姓名">
          <el-input v-model="queryForm.name" clearable placeholder="请输入姓名" style="width: 150px" />
        </el-form-item>
        <el-form-item label="工号">
          <el-input v-model="queryForm.jobNumber" clearable placeholder="请输入工号" style="width: 150px" />
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model="queryForm.mobile" clearable placeholder="请输入手机" style="width: 150px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchAvailableUsers">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        v-loading="loadingAvailableUsers"
        :data="availableUsers"
        border
        height="300px"
        highlight-current-row
        @row-dblclick="handleSelectUser"
      >
        <el-table-column label="工号" prop="jobNumber" width="150" />
        <el-table-column label="姓名" width="120">
          <template #default="{ row }">
            <el-link type="primary" @click="handleSelectUser(row)">{{ row.name }}</el-link>
          </template>
        </el-table-column>
        <el-table-column label="手机" prop="mobile" width="130" />
        <el-table-column label="邮箱" prop="email" min-width="150" />
      </el-table>

      <template #footer>
        <el-button @click="showAddUserDialog = false">取消</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef, watch } from 'vue';
import { Check, Delete, Document, Edit, Plus, User, UserFilled } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppTag from '@/framework/component/AppTag.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import groupApi from '@/application/api/groupApi.ts';
import type { GroupDto } from '@/application/model/dto/GroupDto.ts';
import type { GroupUserDto } from '@/application/model/dto/GroupUserDto.ts';
import DingDeptSelect from '@/application/view/support/select/DingDeptSelect.vue';
import type { DingDeptDto } from '@/application/model/dto/DingDeptDto.ts';
import Notifier from '@/framework/util/Notifier.ts';

const groupGrid = useDataGrid<GroupDto>();
const selectedGroup = ref<GroupDto | null>(null);
const groupUserCounts = ref<Record<number, number>>({});
const groupUsers = ref<(GroupUserDto & { removing?: boolean })[]>([]);
const loadingUsers = ref(false);

const editingInfo = ref(false);
const savingInfo = ref(false);
const editingData = ref<GroupDto>({});
const groupFormRef = useTemplateRef<FormInstance>('groupFormRef');
const infoSnapshot = ref<GroupDto>({});

const showAddUserDialog = ref(false);
const queryForm = ref({
  name: '',
  jobNumber: '',
  mobile: ''
});
const loadingAvailableUsers = ref(false);
const availableUsers = ref<GroupUserDto[]>([]);

const queryGroups = async () => {
  try {
    groupGrid.startLoading();
    const result = await groupApi.query({}, { page: 0, size: 100 });
    groupGrid.updatePage(result);
    await loadUserCounts(result.items);
  } finally {
    groupGrid.finishLoading();
  }
};

const loadUserCounts = async (groups: GroupDto[]) => {
  const counts: Record<number, number> = {};
  for (const g of groups) {
    if (g.id) {
      const users = await groupApi.listUsers(g.id);
      counts[g.id] = users.length;
    }
  }
  groupUserCounts.value = counts;
};

const handleSelectGroup = async (group: GroupDto | null) => {
  selectedGroup.value = group;
  editingInfo.value = false;
  if (group) {
    editingData.value = { ...group };
  }
  if (group?.id) {
    await loadGroupUsers(group.id);
  } else {
    groupUsers.value = [];
  }
};

const loadGroupUsers = async (groupId: number) => {
  try {
    loadingUsers.value = true;
    groupUsers.value = await groupApi.listUsers(groupId);
  } finally {
    loadingUsers.value = false;
  }
};

const handleCreate = () => {
  selectedGroup.value = null;
  editingInfo.value = true;
  editingData.value = { deptCode: '', name: '', active: true, type: 'FUNCTIONAL' };
  groupUsers.value = [];
};

const startEditInfo = () => {
  if (!selectedGroup.value) return;
  infoSnapshot.value = { ...selectedGroup.value };
  editingData.value = { ...selectedGroup.value };
  editingInfo.value = true;
};

const cancelEditInfo = () => {
  if (selectedGroup.value) {
    editingData.value = { ...selectedGroup.value };
  }
  editingInfo.value = false;
};

const handleDingDeptSelect = (dept: DingDeptDto | undefined) => {
  if (editingData.value) {
    editingData.value.dingDept = dept;
  }
};

const saveGroupInfo = async () => {
  await groupFormRef.value?.validate();
  try {
    savingInfo.value = true;
    const resp = await groupApi.save(editingData.value);
    editingInfo.value = false;
    selectedGroup.value = resp;
    editingData.value = { ...resp };
    Notifier.messageSuccess('已保存');
    await queryGroups();
    if (resp.id) {
      await loadGroupUsers(resp.id);
    }
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    savingInfo.value = false;
  }
};

const handleDelete = async () => {
  if (!selectedGroup.value?.id) return;
  const userCount = groupUserCounts.value[selectedGroup.value.id] ?? 0;
  const msg = userCount > 0
    ? `确定要删除用户组【${selectedGroup.value.name}】吗？将同时移除 ${userCount} 个用户。`
    : `确定要删除用户组【${selectedGroup.value.name}】吗？`;
  await Notifier.messageConfirm(msg);
  try {
    await groupApi.delete(selectedGroup.value.id);
    Notifier.messageSuccess('用户组已删除');
    selectedGroup.value = null;
    editingData.value = {};
    groupUsers.value = [];
    await queryGroups();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const searchAvailableUsers = async () => {
  if (!selectedGroup.value?.id) return;
  try {
    loadingAvailableUsers.value = true;
    const keyword = [queryForm.value.name, queryForm.value.jobNumber, queryForm.value.mobile]
      .filter(s => s.trim())
      .join(' ');
    availableUsers.value = await groupApi.listAvailableUsers(selectedGroup.value.id, keyword);
  } finally {
    loadingAvailableUsers.value = false;
  }
};

const resetQuery = () => {
  queryForm.value = { name: '', jobNumber: '', mobile: '' };
  searchAvailableUsers();
};

const handleAddUser = () => {
  if (!selectedGroup.value?.id) {
    Notifier.messageError('请先保存用户组');
    return;
  }
  showAddUserDialog.value = true;
};

const handleSelectUser = async (user: GroupUserDto) => {
  if (!selectedGroup.value?.id || !user.id) return;
  try {
    await groupApi.addUser(selectedGroup.value.id, user.id);
    Notifier.messageSuccess(`已添加用户【${user.name}】`);
    showAddUserDialog.value = false;
    await loadGroupUsers(selectedGroup.value.id);
    groupUserCounts.value[selectedGroup.value.id] = groupUsers.value.length;
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleRemoveUser = async (row: GroupUserDto & { removing?: boolean }) => {
  if (!selectedGroup.value?.id || !row.userId) return;
  await Notifier.messageConfirm(`确定要移除用户【${row.name}】吗？`);
  try {
    row.removing = true;
    await groupApi.removeUser(selectedGroup.value.id, row.userId);
    Notifier.messageSuccess('移除成功');
    await loadGroupUsers(selectedGroup.value.id);
    groupUserCounts.value[selectedGroup.value.id] = groupUsers.value.length;
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    row.removing = false;
  }
};

watch(showAddUserDialog, (val) => {
  if (val) {
    resetQuery();
  }
});

onMounted(queryGroups);
</script>
