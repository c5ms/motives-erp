<template>
  <app-page v-show="!id">
    <app-grid-view :grid="requestGrid" pagination query-form-label-width="6em" show-query-form @query="queryRequest">
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #form>
        <app-grid-param label="编号">
          <el-input v-model="requestGridParams.query.no" clearable placeholder="编号" />
        </app-grid-param>
        <app-grid-param label="进舱编号">
          <el-input v-model="requestGridParams.query.loadingNo" clearable placeholder="进舱编号" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="requestGridParams.query.customerId" clearable placeholder="客户" />
        </app-grid-param>
        <app-grid-param label="货物类型">
          <app-dict-select v-model="requestGridParams.query.goodType" :dictionary="SysDictionary.DeliveryType" clearable placeholder="货物类型" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="requestGridParams.query.status" :dictionary="SysDictionary.ShipmentOrderStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="物流状态">
          <app-dict-select v-model="requestGridParams.query.shipmentProgress" :dictionary="SysDictionary.ShipmentProgress" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRequest()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryRequest(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="requestGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: ShipmentOrderDto[]) => requestGrid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="编号" prop="no" width="130" fixed="left" :formatter="appGridFormatter.link(handleOpenDetail)" />
          <el-table-column label="进舱编号" prop="loadingNo" width="130" />
          <el-table-column label="客户" prop="customer.shortName" width="150" />
          <el-table-column label="货物类型" prop="goodType" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
          <el-table-column label="状态" prop="status" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.ShipmentOrderStatus)" />
          <el-table-column label="物流状态" prop="shipmentProgress" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.ShipmentProgress)" />
          <el-table-column label="交付日期" prop="deliveryDate" width="120" align="center" :formatter="appGridFormatter.date('YYYY-MM-DD')" />
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window v-if="requestCreator.isEdit" :editor="requestCreator" title="新建出运单" width="500px" @close="requestCreator.close()">
      <app-editor-view :editor="requestCreator" @submit="saveNewRequest">
        <el-form ref="CreateFormRef" :model="requestCreator.data" label-width="6em">
          <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="requestCreator.data.customerId" placeholder="请选择客户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择货物类型' }]" label="货物类型" prop="goodType">
            <app-dict-select v-model="requestCreator.data.goodType" :dictionary="SysDictionary.DeliveryType" placeholder="请选择货物类型" />
          </el-form-item>
        </el-form>
      </app-editor-view>
    </app-editor-window>
  </app-page>

  <shipment-order-edit v-if="id" :id="id" @back="backToList" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef } from 'vue';
import { Plus, Search, RefreshLeft } from '@element-plus/icons-vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';

import ShipmentOrderEdit from '@/application/view/domain/delivery/ShipmentOrderEdit.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import notifier from '@/framework/util/Notifier.ts';
import { get } from '@vueuse/core';
import type { FormInstance } from 'element-plus';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { ShipmentOrderQuery } from '@/application/model/query/ShipmentOrderQuery';

const requestGrid = useDataGrid<ShipmentOrderDto>();
const requestGridParams = useDataGridParams<ShipmentOrderQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const requestCreator = useDataEditor<ShipmentOrderDto>();
const CreateFormRef = ref<FormInstance>();

const queryRequest = async (reset: boolean = false) => {
  try {
    reset && requestGridParams.reset();
    requestGrid.startLoading();
    const result = await shipmentOrderApi.query(requestGridParams.query, requestGrid.page);
    requestGrid.updatePage(result);
  } finally {
    requestGrid.finishLoading();
  }
};

function handleOpenDetail(row: ShipmentOrderDto) {
  if (row?.id) openById(row.id);
}

function handleCreate() {
  requestCreator.edit({
    customerId: undefined as unknown as number,
    goodType: undefined,
  });
}

async function saveNewRequest() {
  await get(CreateFormRef)?.validate();
  try {
    requestCreator.startWriting();
    const saved = await shipmentOrderApi.save(requestCreator.data);
    requestCreator.close();
    notifier.messageSuccess('出运单已保存');
    openById(saved.id!);
    await queryRequest();
  } finally {
    requestCreator.finishWriting();
  }
}

onBackToList(() => queryRequest());
onMounted(queryRequest);
</script>
