<template>
  <el-dialog v-model="visible" append-to-body width="60%" @close="handleClose" title="选择人员">
    <div class="p-2 size-full h-[50vh]">
      <app-grid-view :grid="userGrid" pagination query-form-label-width="5em" show-query-form @query="queryUser">
        <template #form>
          <app-grid-param label="姓名">
            <el-input v-model="userGridParams.query.name" clearable placeholder="请输入姓名" />
          </app-grid-param>
          <app-grid-param label="工号">
            <el-input v-model="userGridParams.query.jobNumber" clearable placeholder="请输入工号" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryUser()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryUser(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="userGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelectUser">
            <el-table-column label="#" prop="id" width="60" />
            <el-table-column label="姓名" prop="name" width="120" :formatter="appGridFormatter.link(handleSelectUser)" />
            <el-table-column label="工号" prop="jobNumber" width="100" />
            <el-table-column label="部门" prop="departmentName" min-width="150" />
            <el-table-column label="岗位" prop="position" width="120" />
            <el-table-column label="手机" prop="mobile" width="130" />
            <el-table-column label="邮箱" prop="email" min-width="150" />
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import dingUserApi from '@/application/api/dingUserApi.ts';
import type { DingUserDto } from '@/application/model/dto/DingUserDto';
import type { DingUserQuery } from '@/application/model/query/DingUserQuery';

const emits = defineEmits<{
  change: [user: DingUserDto | null];
}>();

const visible = defineModel<boolean>();

const userGrid = useDataGrid<DingUserDto>();
const userGridParams = useDataGridParams<DingUserQuery>({});

const queryUser = async (reset: boolean = false) => {
  try {
    reset && userGridParams.reset();
    userGridParams.query.active = true;
    userGrid.startLoading();
    const result = await dingUserApi.query(userGridParams.query, userGrid.pagination);
    userGrid.updatePage(result);
  } finally {
    userGrid.finishLoading();
  }
};

const handleSelectUser = (row: DingUserDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, newVal => {
  if (newVal) {
    queryUser();
  }
});
</script>