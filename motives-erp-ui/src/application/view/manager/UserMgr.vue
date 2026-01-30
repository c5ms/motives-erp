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
          <el-table-column label="手机" prop="mobile" align="left" width="120"/>
          <el-table-column label="部门" prop="departmentName" align="left" width="160"/>
          <el-table-column label="职位" prop="position" align="left" width="140"/>
          <el-table-column label="状态" v-slot="{row}" align="center" width="80">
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
                <el-tag v-for="deptId in userEditor.data.deptList" :key="deptId">
                  部门ID: {{ deptId }}
                </el-tag>
              </div>
            </el-descriptions-item>
          </el-descriptions>

          <!-- 角色信息 -->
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
import {onMounted, ref} from "vue";
import {Refresh, Search, Undo, Upload} from "@icon-park/vue-next";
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
import UserImportDialog from "@/application/view/domain/user/UserImportDialog.vue";
import DeptSelect from "@/application/view/support/select/DeptSelect.vue";

const userEditor = useDataEditor<DingUserDto>();
const userGridQuery = useDataGridParams<DingUserQuery>({})
const userGrid = useDataGrid<DingUserDto>();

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

const handleEdit = (user: DingUserDto) => {
  userEditor.edit(user);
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
