<template>
  <app-page>
    <div class="flex h-full gap-2">
      <app-panel :icon="UserFilled" class="w-[420px]" title="角色列表">
        <template #buttons>
          <el-button :icon="Plus" type="primary" size="small" @click="handleCreate">新建</el-button>
        </template>
        <el-table
          :data="roleGrid.rows"
          border
          height="100%"
          highlight-current-row
          row-key="id"
          @current-change="handleSelectRole"
        >
          <el-table-column label="状态" width="70" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.permissions?.length" type="success">已配置</app-tag>
              <app-tag v-else type="warning">未配置</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="角色名称" min-width="120">
            <template #default="{ row }">
              <el-link type="primary" @click="handleSelectRole(row)">{{ row.name }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="权限数" width="70" align="center">
            <template #default="{ row }">
              <span>{{ row.permissions?.length ?? 0 }}</span>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>

      <div class="grow flex flex-col gap-2 sticky top-0">
        <el-empty v-if="!selectedRole && !editingInfo" description="请选择角色以查看详情" />

        <template v-if="selectedRole || editingInfo">
          <app-panel :icon="Document" title="角色基本信息"  >
            <template #buttons>
              <template v-if="!editingInfo">
                <el-button :icon="Edit" type="primary" size="small" @click="startEditInfo">编辑</el-button>
                <el-button :icon="Delete" type="danger" size="small" @click="handleDelete">删除</el-button>
              </template>
              <template v-else>
                <el-button :icon="Check" :loading="savingInfo" type="primary" size="small" @click="saveRoleInfo">保存</el-button>
                <el-button size="small" @click="cancelEditInfo">取消</el-button>
              </template>
            </template>

            <el-form ref="roleFormRef" :model="editingData" label-width="6em" :disabled="!editingInfo" @submit.prevent>
              <div class="grid grid-cols-2 gap-x-4">
                <el-form-item label="角色名称" prop="name" :rules="[{ required: true, message: '角色名称必填' }]">
                  <el-input v-model.trim="editingData.name" clearable maxlength="100" placeholder="角色名称" />
                </el-form-item>
                <el-form-item label="权限数量">
                  <span>{{ editingData.permissions?.length ?? 0 }} 个</span>
                </el-form-item>
              </div>
            </el-form>
          </app-panel>

          <el-tabs v-model="activeTab" type="border-card" class="grow flex flex-col">
            <el-tab-pane label="菜单授权" name="menus" class="grow flex flex-col">
              <template #label>
                  <span class="flex items-center gap-1">
                    <el-icon><Menu /></el-icon>
                    菜单授权
                  </span>
              </template>
              <div class="flex justify-end mb-2">
                <el-button :icon="Check" :loading="savingMenus" type="primary" size="small" :disabled="!selectedRole?.id" @click="saveMenus">保存</el-button>
              </div>
              <el-empty v-if="!selectedRole?.id && editingInfo" description="保存角色后可授权菜单" />
              <el-table
                v-else
                ref="menuTableRef"
                v-loading="loadingMenus || loadingMenuTree"
                :data="menuTree"
                :tree-props="{ children: 'children' }"
                :default-expand-all="true"
                :row-class-name="getMenuRowClass"
                border
                height="100%"
                row-key="id"
                show-overflow-tooltip
                @selection-change="handleMenuSelectionChange"
              >
                <el-table-column type="selection" width="55" align="center" />
                <el-table-column label="菜单名称" min-width="150" prop="name" />
                <el-table-column label="类型" width="80" prop="type" align="center">
                  <template #default="{ row }">
                    <app-tag v-if="row.type === 'MENU' && !row.path" type="primary">目录</app-tag>
                    <app-tag v-else-if="row.type === 'MENU'" type="success">菜单</app-tag>
                    <app-tag v-else-if="row.type === 'BUTTON'" type="warning">按钮</app-tag>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column label="已授权" width="80" align="center">
                  <template #default="{ row }">
                    <app-tag v-if="isMenuAuthorized(row.id)" type="success">已授权</app-tag>
                    <span v-else class="text-gray-400">未授权</span>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="70" prop="status" align="center">
                  <template #default="{ row }">
                    <app-tag v-if="row.status === 'ACTIVE'" type="success">启用</app-tag>
                    <app-tag v-else-if="row.status === 'DISABLED'" type="danger">禁用</app-tag>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column label="路径" min-width="120" prop="path">
                  <template #default="{ row }">{{ row.path || '-' }}</template>
                </el-table-column>
                <el-table-column label="权限标识" min-width="120" prop="perms">
                  <template #default="{ row }">{{ row.perms || '-' }}</template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="功能授权" name="permissions" class="grow flex flex-col">
              <template #label>
                  <span class="flex items-center gap-1">
                    <el-icon><Key /></el-icon>
                    功能授权
                  </span>
              </template>
              <div class="flex justify-end mb-2">
                <el-button :icon="Edit" type="primary" size="small" :disabled="!selectedRole?.id" @click="startEditPermissions">编辑权限</el-button>
              </div>
              <div v-loading="!selectedRole" class="flex flex-wrap gap-1 p-2">
                <app-tag v-for="p in permissionLabelList(selectedRole?.permissions)" :key="p.code" plain>{{ p.label }}</app-tag>
                <span v-if="!selectedRole?.permissions?.length" class="text-gray-400">未配置权限</span>
              </div>
            </el-tab-pane>
            <el-tab-pane label="用户授权" name="users" class="grow flex flex-col">
              <template #label>
                  <span class="flex items-center gap-1">
                    <el-icon><User /></el-icon>
                    用户授权
                  </span>
              </template>
              <div class="flex justify-end mb-2">
                <el-button :icon="Plus" type="primary" size="small" :disabled="!selectedRole?.id" @click="handleAddUser">添加用户</el-button>
              </div>
              <el-empty v-if="!selectedRole?.id && editingInfo" description="保存角色后可添加用户" />
              <el-table v-else v-loading="loadingUsers" :data="roleUsers" border height="100%">
                <el-table-column label="工号" prop="jobNumber" width="150" />
                <el-table-column label="姓名" prop="name" width="120" />
                <el-table-column label="手机" prop="mobile" width="130" />
                <el-table-column label="部门" prop="departmentName" min-width="150" />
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
            </el-tab-pane>
          </el-tabs>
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
        <el-table-column label="部门" prop="departmentName" min-width="150" />
      </el-table>

      <template #footer>
        <el-button @click="showAddUserDialog = false">取消</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showEditPermissionsDialog" append-to-body title="编辑角色权限" width="800px">
      <RolePermissionSelector
        :model-value="editingPermissions"
        @update:model-value="editingPermissions = $event"
      />
      <template #footer>
        <el-button :loading="savingPermissions" type="primary" @click="savePermissions">保存</el-button>
        <el-button @click="showEditPermissionsDialog = false">取消</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef, watch } from 'vue';
import { Check, Delete, Document, Edit, Key, Menu, Plus, User, UserFilled } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppTag from '@/framework/component/AppTag.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import roleApi from '@/application/api/roleApi.ts';
import menuApi from '@/application/api/menuApi.ts';
import type { RoleDto } from '@/application/model/dto/RoleDto.ts';
import type { UserDto } from '@/application/model/dto/UserDto.ts';
import type { MenuDto } from '@/application/model/dto/MenuDto.ts';
import RolePermissionSelector from '@/application/view/domain/user/RolePermissionSelector.vue';
import permissions from '@/application/common/permissions.ts';
import Notifier from '@/framework/util/Notifier.ts';

const roleGrid = useDataGrid<RoleDto>();
const selectedRole = ref<RoleDto | null>(null);
const roleUsers = ref<(UserDto & { removing?: boolean })[]>([]);
const loadingUsers = ref(false);
const activeTab = ref('menus');

const editingInfo = ref(false);
const savingInfo = ref(false);
const editingData = ref<RoleDto>({});
const roleFormRef = useTemplateRef<FormInstance>('roleFormRef');

const showAddUserDialog = ref(false);
const queryForm = ref({ name: '', jobNumber: '', mobile: '' });
const loadingAvailableUsers = ref(false);
const availableUsers = ref<UserDto[]>([]);

const showEditPermissionsDialog = ref(false);
const editingPermissions = ref<string[]>([]);
const savingPermissions = ref(false);

const loadingMenus = ref(false);
const loadingMenuTree = ref(false);
const roleMenus = ref<MenuDto[]>([]);
const menuTree = ref<MenuDto[]>([]);
const selectedMenuIds = ref<number[]>([]);
const savingMenus = ref(false);
const menuTableRef = useTemplateRef<any>('menuTableRef');

const permissionByCode = new Map(Object.values(permissions).map(p => [p.code, p]));

function permissionLabelList(codes?: string[]): { code: string; label: string }[] {
  if (!codes?.length) return [];
  return codes.map(code => {
    const p = permissionByCode.get(code);
    return { code, label: p ? `${p.group}/${p.label}` : code };
  });
}

const queryRoles = async () => {
  try {
    roleGrid.startLoading();
    const result = await roleApi.query({}, { page: 0, size: 100 });
    roleGrid.updatePage(result);
  } finally {
    roleGrid.finishLoading();
  }
};

const handleSelectRole = async (role: RoleDto | null) => {
  selectedRole.value = role;
  editingInfo.value = false;
  menuTree.value = [];
  roleMenus.value = [];
  roleUsers.value = [];
  if (role) {
    editingData.value = { ...role };
  }
  if (role?.id) {
    await loadMenuTree();
    await loadRoleMenus(role.id);
    await loadRoleUsers(role.id);
    setMenuSelection();
  }
};

const loadRoleMenus = async (roleId: number) => {
  try {
    loadingMenus.value = true;
    roleMenus.value = await roleApi.listMenusByRole(roleId);
  } finally {
    loadingMenus.value = false;
  }
};

const loadMenuTree = async () => {
  try {
    loadingMenuTree.value = true;
    menuTree.value = await menuApi.tree();
  } finally {
    loadingMenuTree.value = false;
  }
};

const setMenuSelection = () => {
  selectedMenuIds.value = roleMenus.value.map(m => m.id!);
  menuTableRef.value?.clearSelection();
  selectedMenuIds.value.forEach(id => {
    menuTableRef.value?.toggleRowSelection({ id }, true);
  });
};

const isMenuAuthorized = (menuId: number | undefined) => {
  if (!menuId) return false;
  return roleMenus.value.some(m => m.id === menuId);
};

const getMenuRowClass = ({ row }: { row: MenuDto }) => {
  return isMenuAuthorized(row.id) ? '' : 'row-unauthorized';
};

const loadRoleUsers = async (roleId: number) => {
  try {
    loadingUsers.value = true;
    roleUsers.value = await roleApi.listUsersByRole(roleId);
  } finally {
    loadingUsers.value = false;
  }
};

const handleCreate = () => {
  selectedRole.value = null;
  editingInfo.value = true;
  editingData.value = { name: '', permissions: [] };
  roleUsers.value = [];
};

const startEditInfo = () => {
  if (!selectedRole.value) return;
  editingData.value = { ...selectedRole.value };
  editingInfo.value = true;
};

const cancelEditInfo = () => {
  if (selectedRole.value) {
    editingData.value = { ...selectedRole.value };
  }
  editingInfo.value = false;
};

const saveRoleInfo = async () => {
  await roleFormRef.value?.validate();
  try {
    savingInfo.value = true;
    const resp = await roleApi.save(editingData.value);
    editingInfo.value = false;
    selectedRole.value = resp;
    editingData.value = { ...resp };
    Notifier.messageSuccess('已保存');
    await queryRoles();
    if (resp.id) {
      await loadRoleUsers(resp.id);
    }
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    savingInfo.value = false;
  }
};

const handleDelete = async () => {
  if (!selectedRole.value?.id) return;
  const userCount = roleUsers.value.length;
  const msg = userCount > 0
    ? `确定要删除角色【${selectedRole.value.name}】吗？将同时移除 ${userCount} 个用户的授权。`
    : `确定要删除角色【${selectedRole.value.name}】吗？`;
  await Notifier.messageConfirm(msg);
  try {
    await roleApi.delete(selectedRole.value.id);
    Notifier.messageSuccess('角色已删除');
    selectedRole.value = null;
    editingData.value = {};
    roleUsers.value = [];
    await queryRoles();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const searchAvailableUsers = async () => {
  if (!selectedRole.value?.id) return;
  try {
    loadingAvailableUsers.value = true;
    const keyword = [queryForm.value.name, queryForm.value.jobNumber, queryForm.value.mobile]
      .filter(s => s.trim())
      .join(' ');
    availableUsers.value = await roleApi.listAvailableUsersByRole(selectedRole.value.id, keyword);
  } finally {
    loadingAvailableUsers.value = false;
  }
};

const resetQuery = () => {
  queryForm.value = { name: '', jobNumber: '', mobile: '' };
  searchAvailableUsers();
};

const handleAddUser = () => {
  if (!selectedRole.value?.id) {
    Notifier.messageError('请先保存角色');
    return;
  }
  showAddUserDialog.value = true;
};

const handleSelectUser = async (user: UserDto) => {
  if (!selectedRole.value?.id || !user.id) return;
  try {
    await roleApi.addUserToRole(selectedRole.value.id, user.id);
    Notifier.messageSuccess(`已添加用户【${user.name}】`);
    showAddUserDialog.value = false;
    await loadRoleUsers(selectedRole.value.id);
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleRemoveUser = async (row: UserDto & { removing?: boolean }) => {
  if (!selectedRole.value?.id || !row.id) return;
  await Notifier.messageConfirm(`确定要移除用户【${row.name}】吗？`);
  try {
    row.removing = true;
    await roleApi.removeUserFromRole(selectedRole.value.id, row.id);
    Notifier.messageSuccess('移除成功');
    await loadRoleUsers(selectedRole.value.id);
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    row.removing = false;
  }
};

const startEditPermissions = () => {
  if (!selectedRole.value) return;
  editingPermissions.value = [...(selectedRole.value.permissions ?? [])];
  showEditPermissionsDialog.value = true;
};

const savePermissions = async () => {
  if (!selectedRole.value?.id) return;
  try {
    savingPermissions.value = true;
    const resp = await roleApi.save({
      id: selectedRole.value.id,
      name: selectedRole.value.name,
      permissions: editingPermissions.value,
    });
    selectedRole.value = resp;
    editingData.value = { ...resp };
    Notifier.messageSuccess('权限已保存');
    showEditPermissionsDialog.value = false;
    await queryRoles();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    savingPermissions.value = false;
  }
};

watch(showAddUserDialog, (val) => {
  if (val) {
    resetQuery();
  }
});

const handleMenuSelectionChange = (selection: MenuDto[]) => {
  selectedMenuIds.value = selection.map(m => m.id!);
};

const saveMenus = async () => {
  if (!selectedRole.value?.id) return;
  try {
    savingMenus.value = true;
    await roleApi.saveRoleMenus(selectedRole.value.id, selectedMenuIds.value);
    roleMenus.value = await roleApi.listMenusByRole(selectedRole.value.id);
    Notifier.messageSuccess('菜单授权已保存');
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    savingMenus.value = false;
  }
};

onMounted(queryRoles);
</script>

<style scoped>
.row-unauthorized {
  color: #9ca3af;
  opacity: 0.6;
}
</style>
