<template>
  <app-page>
    <app-grid-view :grid="userGrid" pagination show-query-form use-auto-height @query="queryUser()">
      <template #form>
        <app-grid-param label="部门">
          <dept-select v-model="userGridQuery.query.deptId"/>
        </app-grid-param>
        <app-grid-param label="姓名">
          <el-input v-model="userGridQuery.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
      </template>

      <!--      <template #title>-->
      <!--        <el-button :icon="Upload" type="warning" @click="handleImport()">导入用户</el-button>-->
      <!--      </template>-->

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryUser()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryUser(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="userGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" align="right" width="60"/>
          <el-table-column label="头像" v-slot="{row}" align="center" width="80">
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
          <el-table-column label="用户ID" prop="userId" align="left" width="150"/>
          <el-table-column label="姓名" prop="name" align="left" width="100" :formatter="appGridFormatter.link(handleEdit)"/>
          <el-table-column label="工号" prop="jobNumber" align="left" width="150"/>
          <el-table-column label="邮箱" prop="email" align="left" width="180"/>
          <el-table-column label="手机" prop="mobile" align="left" width="130"/>
          <el-table-column label="部门" prop="departmentName" align="left" width="160"/>
          <el-table-column label="职位" prop="position" align="left" width="140"/>
          <el-table-column label="状态" v-slot="{row}" align="center" width="80">
            <app-tag v-if="row.active" type="success">启用</app-tag>
            <app-tag v-else type="warning">禁用</app-tag>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="入职日期" prop="hiredDate" width="130"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" align="center" label="最后登录" prop="lastLoginTime" width="150"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="130">
            <el-button :icon="Refresh" type="success" @click="handleSync(row)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <!-- 导入用户对话框 -->
    <user-import-dialog v-model="importDialogVisible" @success="handleImportSuccess"/>

    <app-editor-window :editor="userEditor" height="60em" title="用户详情" width="60em">
      <app-editor-view :editor="userEditor" show-logs>
        <div class="p-6 space-y-4">
          <!-- 基本信息 -->
          <el-descriptions :column="2" border >
            <el-descriptions-item label="头像" label-width="6em">
              <el-avatar v-if="userEditor.data.avatar" :size="40" :src="userEditor.data.avatar">
                <template #error>
                  <span class="text-gray-500 text-sm">{{ userEditor.data.name?.charAt(0) || '?' }}</span>
                </template>
              </el-avatar>
              <el-avatar v-else :size="40">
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
            <el-descriptions-item label="状态" label-width="6em">
              <app-tag v-if="userEditor.data.active" type="success">启用</app-tag>
              <app-tag v-else type="warning">禁用</app-tag>
            </el-descriptions-item>
            <el-descriptions-item label="入职日期" label-width="8em">
              {{ userEditor.data.hiredDate ? new Date(userEditor.data.hiredDate).toLocaleDateString('zh-CN') : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="最后登录" label-width="8em">
              {{ userEditor.data.lastLoginTime ? new Date(userEditor.data.lastLoginTime).toLocaleString('zh-CN') : '-' }}
            </el-descriptions-item>
          </el-descriptions>

          <!-- 部门层级信息 -->
          <el-descriptions :column="2" border title="部门信息">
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

   
          <!-- 部门信息 -->
          <el-descriptions v-if="userEditor.data.deptList && userEditor.data.deptList.length > 0" :column="1" border title="所属部门">
            <el-descriptions-item label="部门列表" label-width="8em">
              <div class="flex flex-wrap gap-1">
                <el-tag v-for="deptId in userEditor.data.deptList" :key="deptId">
                  部门ID: {{ deptId }}
                </el-tag>
              </div>
            </el-descriptions-item>
          </el-descriptions>

          <!-- 角色授权 -->
          <app-panel title="角色授权">
            <template #buttons>
              <template v-if="!rolesEditing">
                <el-button size="small" type="primary" @click="startEditRoles">修改</el-button>
              </template>
              <template v-else>
                <el-button :icon="Check" :loading="savingRoles" size="small" type="primary" @click="saveUserRoles">保存</el-button>
                <el-button size="small" @click="cancelEditRoles">取消</el-button>
              </template>
            </template>
            <div v-if="!rolesEditing" class="flex flex-wrap gap-1">
              <app-tag v-for="id in (userEditor.data.roleIds ?? [])" :key="id" type="info">
                {{ roleNameById(id) }}
              </app-tag>
              <span v-if="!userEditor.data.roleIds?.length" class="text-gray-400">—</span>
            </div>
            <div v-else class="role-checkbox-list">
              <el-checkbox-group v-model="userEditor.data.roleIds">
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
import { onMounted, ref } from "vue";
import { Check, Refresh, Search, Undo } from "@icon-park/vue-next";
import AppPage from "@/framework/layout/AppPage.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppTag from "@/framework/component/AppTag.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import { SystemFormats } from "@/application/common/const.ts";
import notifier from "@/framework/util/Notifier.ts";
import type { DingUserQuery } from "@/application/model/query/DingUserQuery.ts";
import type { DingUserDto } from "@/application/model/dto/DingUserDto.ts";
import type { RoleDto } from "@/application/model/dto/RoleDto.ts";
import dingUserApi from "@/application/api/dingUserApi.ts";
import roleApi from "@/application/api/roleApi.ts";
import UserImportDialog from "@/application/view/domain/user/UserImportDialog.vue";
import DeptSelect from "@/application/view/support/select/DeptSelect.vue";

const userEditor = useDataEditor<DingUserDto>();
const userGridQuery = useDataGridParams<DingUserQuery>({});
const userGrid = useDataGrid<DingUserDto>();
const roleList = ref<RoleDto[]>([]);
const savingRoles = ref(false);
const rolesEditing = ref(false);
const roleIdsSnapshot = ref<number[]>([]);

const importDialogVisible = ref(false);

function roleNameById(id: number) {
  return roleList.value.find((r) => r.id === id)?.name ?? id;
}

function startEditRoles() {
  roleIdsSnapshot.value = [...(userEditor.data.roleIds ?? [])];
  rolesEditing.value = true;
}

function cancelEditRoles() {
  userEditor.data.roleIds = [...roleIdsSnapshot.value];
  rolesEditing.value = false;
}

const queryUser = async (reset = false) => {
  try {
    reset && userGridQuery.reset();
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
    notifier.messageSuccess("角色已保存");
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
    notifier.messageError("用户ID不能为空");
    return;
  }
  try {
    await dingUserApi.syncByUserId(user.userId);
    notifier.messageSuccess("用户同步成功");
    await queryUser();
  } catch (error) {
    notifier.messageError("用户同步失败");
  }
};

const handleImport = () => {
  importDialogVisible.value = true;
};

const handleImportSuccess = async () => {
  await queryUser();
};

onMounted(async () => {
  roleList.value = (await roleApi.list()) ?? [];
  await queryUser();
});
</script>

<style scoped>
.role-checkbox-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 16px;
}
.role-checkbox-list :deep(.role-checkbox-item) {
  display: inline-block;
  width: 8em;
}
</style>
