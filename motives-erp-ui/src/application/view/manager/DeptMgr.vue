<template>
  <app-page>
    <div class="flex h-full gap-2">
      <app-panel :icon="UserFilled" class="w-[420px]" title="部门列表">
        <template #buttons>
          <el-button :icon="Plus" type="primary" size="small" @click="handleCreate">新建</el-button>
        </template>
        <el-table
          :data="deptGrid.rows"
          border
          height="100%"
          highlight-current-row
          row-key="id"
          @current-change="handleSelectDept"
        >
          <el-table-column label="状态" width="70" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.active" type="success">启用</app-tag>
              <app-tag v-else type="danger">禁用</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="部门名称" min-width="120">
            <template #default="{ row }">
              <el-link type="primary" @click="handleSelectDept(row)">{{ row.name }}</el-link>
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
        <el-empty v-if="!selectedDept && !editingInfo" description="请选择部门以查看详情" />

        <template v-if="selectedDept || editingInfo">
          <app-panel :icon="Document" title="部门基本信息">
            <template #buttons>
              <template v-if="!editingInfo">
                <el-button :icon="Edit" type="primary" size="small" @click="startEditInfo">编辑</el-button>
                <el-button :icon="Delete" type="danger" size="small" @click="handleDelete">删除</el-button>
              </template>
              <template v-else>
                <el-button :icon="Check" :loading="savingInfo" type="primary" size="small" @click="saveDeptInfo">保存</el-button>
                <el-button size="small" @click="cancelEditInfo">取消</el-button>
              </template>
            </template>

            <el-form ref="deptFormRef" :model="editingData" label-width="6em" :disabled="!editingInfo" @submit.prevent>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="部门编号" prop="deptCode" :rules="[{ required: true, message: '部门编号必填' }]">
                  <el-input v-model.trim="editingData.deptCode" clearable maxlength="50" placeholder="部门编号" />
                </el-form-item>
                <el-form-item label="部门名称" prop="name" :rules="[{ required: true, message: '部门名称必填' }]">
                  <el-input v-model.trim="editingData.name" clearable maxlength="100" placeholder="部门名称" />
                </el-form-item>
                <el-form-item label="钉钉部门" prop="dingDeptId">
                  <DingDeptSelect
                    v-model="editingData.dingDeptId"
                    :disabled="!editingInfo"
                    clearable
                    placeholder="选择钉钉部门"
                    @select="handleDingDeptSelect"
                  />
                </el-form-item>
                <el-form-item label="部门类型" prop="type" :rules="[{ required: true, message: '部门类型必填' }]">
                  <app-dict-select v-model="editingData.type" :disabled="!editingInfo" :dictionary="SysDictionary.DeptType" placeholder="选择部门类型" />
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

          <app-panel :icon="User" class="grow" title="部门内用户">
            <template #buttons>
              <el-button :icon="Plus" type="primary" size="small" :disabled="!selectedDept?.id" @click="handleAddUser">添加用户</el-button>
            </template>

            <el-empty v-if="!selectedDept?.id && editingInfo" description="保存部门后可添加用户" />
            <el-table v-else v-loading="loadingUsers" :data="deptUsers" border height="100%">
              <el-table-column label="工号" prop="jobNumber" width="150" />
              <el-table-column label="姓名" prop="name" width="120" />
              <el-table-column label="手机" prop="mobile" width="130" />
              <el-table-column label="状态" width="80" align="center">
                <template #default="{ row }">
                  <app-tag v-if="row.active" type="success">启用</app-tag>
                  <app-tag v-else type="danger">禁用</app-tag>
                </template>
              </el-table-column>
              <el-table-column label="角色" min-width="150">
                <template #default="{ row }">
                  <template v-if="userRoleMap[row.id!]?.length">
                    <app-tag v-for="rid in userRoleMap[row.id!]" :key="rid" plain class="mr-1">{{ roleNameMap[rid] || rid }}</app-tag>
                  </template>
                  <span v-else class="text-gray-400">未授权</span>
                </template>
              </el-table-column>
              <el-table-column label="采购职责" min-width="120">
                <template #default="{ row }">
                  <template v-if="userPositionMap[row.id!]?.length">
                    <app-tag v-for="pid in userPositionMap[row.id!]" :key="pid" plain class="mr-1">{{ positionNameMap[pid] || pid }}</app-tag>
                  </template>
                  <span v-else class="text-gray-400">未授权</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" align="center" width="180">
                <template #default="{ row }">
                  <el-button type="primary" link @click="openRoleDialog(row)">设置角色</el-button>
                  <el-button type="primary" link @click="openPositionDialog(row)">设置职责</el-button>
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
        ref="availableUserTableRef"
        v-loading="loadingAvailableUsers"
        :data="availableUsers"
        border
        height="300px"
        row-key="id"
        @row-click="handleRowClick"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column label="工号" prop="jobNumber" width="150" />
        <el-table-column label="姓名" width="120">
          <template #default="{ row }">
            <span>{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column label="手机" prop="mobile" width="130" />
        <el-table-column label="邮箱" prop="email" min-width="150" />
      </el-table>

      <template #footer>
        <span class="text-gray-500 mr-4">已选择 {{ selectedUsers.length }} 人</span>
        <el-button :disabled="selectedUsers.length === 0" :loading="addingUsers" type="primary" @click="handleBatchAddUsers">确定添加</el-button>
        <el-button @click="showAddUserDialog = false">取消</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleDialogVisible" append-to-body title="设置用户角色" width="500px" @open="loadRoleList">
      <el-form label-width="6em">
        <el-form-item label="用户">
          <el-input :model-value="roleDialogUserName" disabled />
        </el-form-item>
        <el-form-item label="部门">
          <el-input :model-value="selectedDept?.name" disabled />
        </el-form-item>
      </el-form>
      <el-checkbox-group v-model="roleDialogChecked" class="ml-16">
        <div v-for="role in roleList" :key="role.id" class="mb-2">
          <el-checkbox :value="role.id">{{ role.name }}</el-checkbox>
        </div>
      </el-checkbox-group>
      <el-empty v-if="!roleList.length" description="暂无可用角色" />

      <template #footer>
        <el-button :loading="savingRoles" type="primary" @click="saveUserRoles">保存</el-button>
        <el-button @click="roleDialogVisible = false">取消</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="positionDialogVisible" append-to-body title="设置用户采购职责" width="500px" @open="loadPositionList">
      <el-form label-width="6em">
        <el-form-item label="用户">
          <el-input :model-value="positionDialogUserName" disabled />
        </el-form-item>
        <el-form-item label="部门">
          <el-input :model-value="selectedDept?.name" disabled />
        </el-form-item>
      </el-form>
      <el-checkbox-group v-model="positionDialogChecked" class="ml-16">
        <div v-for="pos in positionList" :key="pos.id" class="mb-2">
          <el-checkbox :value="pos.id">{{ pos.name }}</el-checkbox>
        </div>
      </el-checkbox-group>
      <el-empty v-if="!positionList.length" description="暂无可用岗位" />

      <template #footer>
        <el-button :loading="savingPositions" type="primary" @click="saveUserPositions">保存</el-button>
        <el-button @click="positionDialogVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef, watch } from 'vue';
import { Check, Delete, Document, Edit, Plus, User, UserFilled } from '@element-plus/icons-vue';
import type { FormInstance, TableInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppTag from '@/framework/component/AppTag.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import deptApi from '@/application/api/deptApi.ts';
import roleApi from '@/application/api/roleApi.ts';
import purchasePositionApi from '@/application/api/purchasePositionApi.ts';
import type { DeptDto } from '@/application/model/dto/DeptDto.ts';
import type { DeptUserDto } from '@/application/model/dto/DeptUserDto.ts';
import type { RoleDto } from '@/application/model/dto/RoleDto.ts';
import type { PurchasePositionDto } from '@/application/model/dto/PurchasePositionDto.ts';
import DingDeptSelect from '@/application/view/domain/user/select/DingDeptSelect.vue';
import type { DingDeptDto } from '@/application/model/dto/DingDeptDto.ts';
import Notifier from '@/framework/util/Notifier.ts';

const deptGrid = useDataGrid<DeptDto>();
const selectedDept = ref<DeptDto | null>(null);
const deptUserCounts = ref<Record<number, number>>({});
const deptUsers = ref<(DeptUserDto & { removing?: boolean })[]>([]);
const loadingUsers = ref(false);

const editingInfo = ref(false);
const savingInfo = ref(false);
const editingData = ref<DeptDto>({});
const deptFormRef = useTemplateRef<FormInstance>('deptFormRef');
const infoSnapshot = ref<DeptDto>({});

const showAddUserDialog = ref(false);
const queryForm = ref({
  name: '',
  jobNumber: '',
  mobile: ''
});
const loadingAvailableUsers = ref(false);
const availableUsers = ref<DeptUserDto[]>([]);
const selectedUsers = ref<DeptUserDto[]>([]);
const addingUsers = ref(false);
const availableUserTableRef = useTemplateRef<TableInstance>('availableUserTableRef');

const roleDialogVisible = ref(false);
const roleDialogUserId = ref<number | null>(null);
const roleDialogUserName = ref('');
const roleDialogChecked = ref<number[]>([]);
const roleList = ref<RoleDto[]>([]);
const roleNameMap = ref<Record<number, string>>({});
const userRoleMap = ref<Record<number, number[]>>({});
const savingRoles = ref(false);

const positionDialogVisible = ref(false);
const positionDialogUserId = ref<number | null>(null);
const positionDialogUserName = ref('');
const positionDialogChecked = ref<number[]>([]);
const positionList = ref<PurchasePositionDto[]>([]);
const positionNameMap = ref<Record<number, string>>({});
const userPositionMap = ref<Record<number, number[]>>({});
const savingPositions = ref(false);

const queryDepts = async () => {
  try {
    deptGrid.startLoading();
    const items = await deptApi.list();
    deptGrid.updatePage({ items, total: items.length });
    await loadUserCounts(items);
  } finally {
    deptGrid.finishLoading();
  }
};

const loadUserCounts = async (depts: DeptDto[]) => {
  const counts: Record<number, number> = {};
  for (const d of depts) {
    if (d.id) {
      const users = await deptApi.listUsers(d.id);
      counts[d.id] = users.length;
    }
  }
  deptUserCounts.value = counts;
};

const handleSelectDept = async (dept: DeptDto | null) => {
  selectedDept.value = dept;
  editingInfo.value = false;
  if (dept) {
    editingData.value = { ...dept };
  }
  if (dept?.id) {
    await loadDeptUsers(dept.id);
  } else {
    deptUsers.value = [];
  }
};

const loadDeptUsers = async (deptId: number) => {
  try {
    loadingUsers.value = true;
    deptUsers.value = await deptApi.listUsers(deptId);
    await loadDeptUserRoles(deptId);
    await loadDeptUserPositions(deptId);
  } finally {
    loadingUsers.value = false;
  }
};

const loadDeptUserRoles = async (deptId: number) => {
  const map: Record<number, number[]> = {};
  for (const user of deptUsers.value) {
    if (user.id) {
      const roleIds = await deptApi.getUserRoles(deptId, user.id);
      map[user.id] = roleIds ?? [];
    }
  }
  userRoleMap.value = map;
};

const loadDeptUserPositions = async (deptId: number) => {
  const map: Record<number, number[]> = {};
  for (const user of deptUsers.value) {
    if (user.id) {
      const positionIds = await deptApi.getUserPositions(deptId, user.id);
      map[user.id] = positionIds ?? [];
    }
  }
  userPositionMap.value = map;
};

const handleCreate = () => {
  selectedDept.value = null;
  editingInfo.value = true;
  editingData.value = { deptCode: '', name: '', active: true, type: 'FUNCTIONAL' };
  deptUsers.value = [];
};

const startEditInfo = () => {
  if (!selectedDept.value) return;
  infoSnapshot.value = { ...selectedDept.value };
  editingData.value = { ...selectedDept.value };
  editingInfo.value = true;
};

const cancelEditInfo = () => {
  if (selectedDept.value) {
    editingData.value = { ...selectedDept.value };
  }
  editingInfo.value = false;
};

const handleDingDeptSelect = (dept: DingDeptDto | undefined) => {
  if (editingData.value) {
    editingData.value.dingDept = dept;
  }
};

const saveDeptInfo = async () => {
  await deptFormRef.value?.validate();
  try {
    savingInfo.value = true;
    const resp = await deptApi.save(editingData.value);
    editingInfo.value = false;
    selectedDept.value = resp;
    editingData.value = { ...resp };
    Notifier.messageSuccess('已保存');
    await queryDepts();
    if (resp.id) {
      await loadDeptUsers(resp.id);
    }
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    savingInfo.value = false;
  }
};

const handleDelete = async () => {
  if (!selectedDept.value?.id) return;
  const userCount = deptUserCounts.value[selectedDept.value.id] ?? 0;
  const msg = userCount > 0
    ? `确定要删除部门【${selectedDept.value.name}】吗？将同时移除 ${userCount} 个用户。`
    : `确定要删除部门【${selectedDept.value.name}】吗？`;
  await Notifier.messageConfirm(msg);
  try {
    await deptApi.delete(selectedDept.value.id);
    Notifier.messageSuccess('部门已删除');
    selectedDept.value = null;
    editingData.value = {};
    deptUsers.value = [];
    await queryDepts();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const searchAvailableUsers = async () => {
  if (!selectedDept.value?.id) return;
  try {
    loadingAvailableUsers.value = true;
    const keyword = [queryForm.value.name, queryForm.value.jobNumber, queryForm.value.mobile]
      .filter(s => s.trim())
      .join(' ');
    availableUsers.value = await deptApi.listAvailableUsers(selectedDept.value.id, keyword);
    selectedUsers.value = [];
  } finally {
    loadingAvailableUsers.value = false;
  }
};

const resetQuery = () => {
  queryForm.value = { name: '', jobNumber: '', mobile: '' };
  searchAvailableUsers();
};

const handleAddUser = () => {
  if (!selectedDept.value?.id) {
    Notifier.messageError('请先保存部门');
    return;
  }
  showAddUserDialog.value = true;
};

const handleRowClick = (row: DeptUserDto) => {
  availableUserTableRef.value?.toggleRowSelection(row);
};

const handleSelectionChange = (users: DeptUserDto[]) => {
  selectedUsers.value = users;
};

const handleBatchAddUsers = async () => {
  if (!selectedDept.value?.id || selectedUsers.value.length === 0) return;
  try {
    addingUsers.value = true;
    const userIds = selectedUsers.value.map(u => u.id).filter((id): id is number => id !== undefined);
    for (const userId of userIds) {
      await deptApi.addUser(selectedDept.value.id, userId);
    }
    Notifier.messageSuccess(`已添加 ${selectedUsers.value.length} 个用户`);
    showAddUserDialog.value = false;
    await loadDeptUsers(selectedDept.value.id);
    deptUserCounts.value[selectedDept.value.id] = deptUsers.value.length;
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    addingUsers.value = false;
  }
};

const handleRemoveUser = async (row: DeptUserDto & { removing?: boolean }) => {
  if (!selectedDept.value?.id || !row.id) return;
  await Notifier.messageConfirm(`确定要移除用户【${row.name}】吗？`);
  try {
    row.removing = true;
    await deptApi.removeUser(selectedDept.value.id, row.id);
    Notifier.messageSuccess('移除成功');
    await loadDeptUsers(selectedDept.value.id);
    deptUserCounts.value[selectedDept.value.id] = deptUsers.value.length;
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    row.removing = false;
  }
};

const loadRoleList = async () => {
  const roles = await roleApi.list();
  roleList.value = roles;
  roleNameMap.value = roles.reduce((acc, r) => { if (r.id) acc[r.id] = r.name ?? ''; return acc; }, {} as Record<number, string>);
};

const openRoleDialog = async (user: DeptUserDto) => {
  if (!selectedDept.value?.id || !user.id) return;
  roleDialogUserId.value = user.id;
  roleDialogUserName.value = user.name ?? '';
  const roleIds = await deptApi.getUserRoles(selectedDept.value.id, user.id);
  roleDialogChecked.value = roleIds ?? [];
  roleDialogVisible.value = true;
};

const saveUserRoles = async () => {
  if (!selectedDept.value?.id || !roleDialogUserId.value) return;
  try {
    savingRoles.value = true;
    await deptApi.setUserRoles(selectedDept.value.id, roleDialogUserId.value, roleDialogChecked.value);
    Notifier.messageSuccess('角色授权已保存');
    roleDialogVisible.value = false;
    await loadDeptUserRoles(selectedDept.value.id);
  } finally {
    savingRoles.value = false;
  }
};

const loadPositionList = async () => {
  const positions = await purchasePositionApi.list();
  positionList.value = positions;
  positionNameMap.value = positions.reduce((acc, p) => { if (p.id) acc[p.id] = p.name ?? ''; return acc; }, {} as Record<number, string>);
};

const openPositionDialog = async (user: DeptUserDto) => {
  if (!selectedDept.value?.id || !user.id) return;
  positionDialogUserId.value = user.id;
  positionDialogUserName.value = user.name ?? '';
  const positionIds = await deptApi.getUserPositions(selectedDept.value.id, user.id);
  positionDialogChecked.value = positionIds ?? [];
  positionDialogVisible.value = true;
};

const saveUserPositions = async () => {
  if (!selectedDept.value?.id || !positionDialogUserId.value) return;
  try {
    savingPositions.value = true;
    await deptApi.setUserPositions(selectedDept.value.id, positionDialogUserId.value, positionDialogChecked.value);
    Notifier.messageSuccess('采购职责已保存');
    positionDialogVisible.value = false;
    await loadDeptUserPositions(selectedDept.value.id);
  } finally {
    savingPositions.value = false;
  }
};

watch(showAddUserDialog, (val) => {
  if (val) {
    resetQuery();
  }
});

onMounted(queryDepts);
</script>
