<template>
  <app-page>
    <app-grid-view :grid="requestGrid" pagination query-form-label-width="5em" show-query-form @query="queryRequest">
      <template #title>

      </template>
      <template #form>
        <app-grid-params-field label="申请单号">
          <el-input v-model.trim="requestGridParams.query.applyNo" clearable placeholder="请输入申请单号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select v-model="requestGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="requestGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRequest()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryRequest(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="requestGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="申请单号" prop="applyVo.no" width="120"/>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column label="物料类型" prop="category" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
          <el-table-column label="款号" prop="styleNo" width="120"/>
          <el-table-column label="需求交期" prop="applyVo.requiredDeliveryDate" width="120" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="需求描述" prop="applyVo.description" min-width="160" show-overflow-tooltip/>
          <el-table-column label="申请备注" prop="applyVo.remark" min-width="120" show-overflow-tooltip/>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialDevRequestStatus)"/>
          <el-table-column label="开始时间" prop="developmentStartDate" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="完成时间" prop="developmentCompletedDate" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="物料ID" prop="completedMaterialId" align="center" width="100"/>
          <el-table-column label="物料品号" prop="completedMaterial.internalMaterialNo" min-width="120" show-overflow-tooltip/>
          <el-table-column label="物料供应商" prop="completedMaterial.supplier.shortName" min-width="120" show-overflow-tooltip/>
          <el-table-column label="需求备注" prop="remark" min-width="120" show-overflow-tooltip/>
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="100">
            <el-button :icon="Edit" @click="openHandle(row)">办理</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-window v-model="handleWindowVisible" @close="handleWindowVisible=false" height="520px" title="开发需求办理" width="560px">
      <material-dev-request-handle  :request-id="selectedRequestId" @saved="onHandleSaved"/>
    </app-window>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref, watch} from "vue";
import {Check, Checklist, Edit, List, Search, Undo} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppWindow from "@/framework/component/AppWindow.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import MaterialDevRequestHandle from "@/application/view/domain/material/MaterialDevRequestHandle.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import type MaterialDevRequestDto from "@/application/model/dto/MaterialDevRequestDto.ts";
import type MaterialDevRequestQuery from "@/application/model/query/MaterialDevRequestQuery.ts";
import materialDevRequestApi from "@/application/api/materialDevRequestApi.ts";

const requestGrid = useDataGrid<MaterialDevRequestDto>();
const requestGridParams = useDataGridParams<MaterialDevRequestQuery>({});

const handleWindowVisible = ref(false);
const selectedRequestId = ref<number | null>(null);

const queryRequest = async (reset = false) => {
  try {
    reset && requestGridParams.reset();
    requestGrid.startLoading();
    const result = await materialDevRequestApi.query(requestGridParams.query, requestGrid.pagination);
    requestGrid.updatePage(result);
  } finally {
    requestGrid.finishLoading();
  }
};

const openHandle = (row: MaterialDevRequestDto) => {
  if (!row?.id) return;
  selectedRequestId.value = row.id;
  handleWindowVisible.value = true;
};

const onHandleSaved = () => {
  handleWindowVisible.value = false;
  selectedRequestId.value = null;
  queryRequest();
};

onMounted(queryRequest);
</script>

<style scoped>
@reference "tailwindcss";

.approval-tabs {
  @apply -mb-1;
}

.approval-tabs :deep(.el-tabs__header) {
  @apply mb-0;
}

.approval-tabs :deep(.el-tabs__nav-wrap::after) {
  @apply bg-gray-200;
}

.approval-tabs :deep(.el-tabs__item) {
  @apply px-4 py-2 text-sm font-medium text-gray-600 transition-colors duration-200;
  @apply hover:text-blue-600;
}

.approval-tabs :deep(.el-tabs__item.is-active) {
  @apply text-blue-600 font-semibold;
}

.approval-tabs :deep(.el-tabs__item .flex) {
  @apply items-center;
}

.approval-tabs :deep(.el-tabs__item .flex span) {
  @apply leading-none;
}

.approval-tabs :deep(.el-tabs__active-bar) {
  @apply bg-blue-600;
  height: 2px;
}
</style>
