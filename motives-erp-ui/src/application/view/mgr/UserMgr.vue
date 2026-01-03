<template>
  <app-page>
    <app-grid-view :grid="userGrid" pagination query-form-label-width="4em" show-query-form use-auto-height @query="queryUser()">
      <template #form>
        <app-grid-params-field label="部门">
          <dept-select v-model="userGridQuery.query.deptId"/>
        </app-grid-params-field>
        <app-grid-params-field label="姓名">
          <el-input v-model="userGridQuery.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleAdd()">同步用户</el-button>
        <el-button :icon="Refresh" type="success" @click="handleSyncByDept()">按部门同步</el-button>
        <el-button :icon="Upload" type="warning" @click="handleImport()">导入用户</el-button>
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
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="120">
            <el-button :icon="Refresh" type="success" @click="handleSync(row)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <!-- 同步用户对话框 -->
    <el-dialog v-model="syncDialogVisible" :close-on-click-modal="false" title="同步用户" width="30em">
      <el-form :model="syncForm" label-width="80px">
        <el-form-item label="用户ID" required>
          <el-input v-model="syncForm.userId" clearable placeholder="请输入钉钉用户ID"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="syncDialogVisible = false">取消</el-button>
        <el-button :loading="syncLoading" type="primary" @click="handleSyncUser">同步</el-button>
      </template>
    </el-dialog>

    <!-- 按部门同步对话框 -->
    <el-dialog v-model="syncDeptDialogVisible" :close-on-click-modal="false" title="按部门同步用户" width="30em">
      <el-form :model="syncDeptForm" label-width="80px">
        <el-form-item label="部门" required>
          <dept-select v-model="syncDeptForm.deptId"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="syncDeptDialogVisible = false">取消</el-button>
        <el-button :loading="syncDeptLoading" type="primary" @click="handleSyncByDeptConfirm">同步</el-button>
      </template>
    </el-dialog>

    <!-- 导入用户对话框 -->
    <user-import-dialog v-model="importDialogVisible" @success="handleImportSuccess"/>

    <app-editor-window :editor="userEditor" height="60em" title="用户详情" width="60em">
      <app-editor-view :editor="userEditor" show-logs>
        <div class="p-6 space-y-4">
          <!-- 用户头像 -->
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

          <!-- 基本信息 -->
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

          <!-- 部门层级信息 -->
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

          <!-- 职位和办公信息 -->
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

          <!-- 部门信息 -->
          <el-descriptions v-if="userEditor.data.deptList && userEditor.data.deptList.length > 0" :column="1" border title="所属部门">
            <el-descriptions-item label="部门列表" label-width="8em">
              <div class="flex flex-wrap gap-1">
                <el-tag v-for="deptId in userEditor.data.deptList" :key="deptId" size="small">
                  部门ID: {{ deptId }}
                </el-tag>
              </div>
            </el-descriptions-item>
          </el-descriptions>

          <!-- 角色信息 -->
          <el-descriptions v-if="userEditor.data.roles && userEditor.data.roles.length > 0" :column="1" border title="角色信息">
            <el-descriptions-item label="角色列表" label-width="8em">
              <div class="flex flex-wrap gap-1">
                <el-tag v-for="role in userEditor.data.roles" :key="role" size="small" type="info">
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
import {onMounted, ref} from "vue";
import {Plus, Refresh, Search, Undo, Upload} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppTag from "@/framework/component/AppTag.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import {SystemFormats} from "@/application/common/const.ts";
import notifier from "@/framework/util/Notifier.ts";
import type {DingUserQuery} from "@/application/model/query/DingUserQuery.ts";
import type {DingUserDto} from "@/application/model/dto/DingUserDto.ts";
import dingUserApi from "@/application/api/dingUserApi.ts";
import UserImportDialog from "@/application/view/component/user/UserImportDialog.vue";
import DeptSelect from "@/application/view/component/support/DeptSelect.vue";

const userEditor = useDataEditor<DingUserDto>();
const userGridQuery = useDataGridParams<DingUserQuery>({})
const userGrid = useDataGrid<DingUserDto>();

// 同步用户相关状态
const syncDialogVisible = ref(false);
const syncLoading = ref(false);
const syncForm = ref({
  userId: ''
});

// 按部门同步相关状态
const syncDeptDialogVisible = ref(false);
const syncDeptLoading = ref(false);
const syncDeptForm = ref({
  deptId: null as number | null
});

// 导入用户相关状态
const importDialogVisible = ref(false);

const queryUser = async (reset: boolean = false) => {
  try {
    reset && userGridQuery.reset();
    userGrid.startLoading();
    const result = await dingUserApi.query(userGridQuery.query, userGrid.pagination);
    userGrid.updatePage(result)
  } finally {
    userGrid.finishLoading();
  }
};

const handleAdd = () => {
  syncForm.value.userId = '';
  syncDialogVisible.value = true;
};

const handleEdit = (user: DingUserDto) => {
  userEditor.edit(user);
};

const handleSyncUser = async () => {
  if (!syncForm.value.userId.trim()) {
    notifier.messageError('请输入用户ID');
    return;
  }

  try {
    syncLoading.value = true;
    const user = await dingUserApi.syncByUserId(syncForm.value.userId.trim());
    notifier.messageSuccess('用户同步成功');
    syncDialogVisible.value = false;
    syncForm.value.userId = '';
    await queryUser();
  } catch (error) {
    notifier.messageError('用户同步失败');
  } finally {
    syncLoading.value = false;
  }
};

const handleSyncByDept = () => {
  syncDeptForm.value.deptId = null;
  syncDeptDialogVisible.value = true;
};

const handleSyncByDeptConfirm = async () => {
  if (!syncDeptForm.value.deptId) {
    notifier.messageError('请选择部门');
    return;
  }

  try {
    syncDeptLoading.value = true;
    const users = await dingUserApi.syncByDeptId(syncDeptForm.value.deptId);
    notifier.messageSuccess(`成功同步 ${users.length} 个用户`);
    syncDeptDialogVisible.value = false;
    syncDeptForm.value.deptId = null;
    await queryUser();
  } catch (error) {
    notifier.messageError('按部门同步用户失败');
  } finally {
    syncDeptLoading.value = false;
  }
};

const handleSync = async (user: DingUser) => {
  if (!user.userId) {
    notifier.messageError('用户ID不能为空');
    return;
  }
  try {
    await dingUserApi.syncByUserId(user.userId);
    notifier.messageSuccess('用户同步成功');
    await queryUser();
  } catch (error) {
    notifier.messageError('用户同步失败');
  }
};

const handleImport = () => {
  importDialogVisible.value = true;
};

const handleImportSuccess = async () => {
  await queryUser();
};

onMounted(async () => {
  await queryUser();
})
</script>
