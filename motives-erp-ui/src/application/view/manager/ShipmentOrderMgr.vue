<template>
  <app-page v-show="!id">
    <app-grid-view :grid="requestGrid" pagination query-form-label-width="6em" show-query-form @query="queryRequest">
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #form>
        <app-grid-param label="出运委托号">
          <el-input v-model="requestGridParams.query.no" clearable placeholder="出运委托号" />
        </app-grid-param>
        <app-grid-param label="发票号">
          <el-input v-model="requestGridParams.query.invoiceNo" clearable placeholder="发票号" />
        </app-grid-param>
        <app-grid-param label="大货单号">
          <el-input v-model="requestGridParams.query.bulkOrderNo" clearable placeholder="大货单号" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="requestGridParams.query.customerId" clearable placeholder="客户" />
        </app-grid-param>
        <app-grid-param label="启运港">
          <app-dict-select v-model="requestGridParams.query.portOfLoading" :dictionary="bizDictionary.Port" clearable placeholder="启运港" />
        </app-grid-param>
        <app-grid-param label="目的港">
          <app-dict-select v-model="requestGridParams.query.portOfDestination" :dictionary="bizDictionary.Port" clearable placeholder="目的港" />
        </app-grid-param>
        <app-grid-param label="交付日期" label-width="5em">
          <app-date-range v-model:end="requestGridParams.query.deliveryDateTo" v-model:start="requestGridParams.query.deliveryDateFrom" picker-type="daterange" />
        </app-grid-param>
        <app-grid-param label="报关模式">
          <app-dict-select v-model="requestGridParams.query.customsType" :dictionary="SysDictionary.CustomsType" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="requestGridParams.query.status" :dictionary="SysDictionary.ShipmentOrderStatus" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRequest()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryRequest(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="requestGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: ShipmentOrderDto[]) => requestGrid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="出运委托号" prop="no" width="130" fixed="left" :formatter="appGridFormatter.link(handleOpenDetail)" />
          <el-table-column label="状态" prop="status" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.ShipmentOrderStatus)" />
          <el-table-column label="物流状态" prop="shipmentProgress" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.ShipmentProgress)" />
          <el-table-column label="报关状态" prop="customsProgress" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.CustomsProgress)" />
          <el-table-column label="交付日期" prop="deliveryDate" width="105" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="客户" prop="customerVo.shortName" width="95" />
          <el-table-column label="买方" prop="buyer.shortName" width="95" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="卖方" prop="seller.shortName" width="95" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="订舱编号" prop="logisticsAcceptanceVo.no" width="120" />
          <el-table-column label="报关编号" prop="customsAcceptanceNo" width="120" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="业务模式" prop="businessMode" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.BusinessMode)" />
          <el-table-column label="货物类型" prop="deliveryType" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
          <el-table-column label="启运港" prop="portOfLoading" width="90" :formatter="appGridFormatter.dict(bizDictionary.Port)" />
          <el-table-column label="目的港" prop="portOfDestination" width="90" :formatter="appGridFormatter.dict(bizDictionary.Port)" />
          <el-table-column label="运输方式" prop="transportType" width="90" :formatter="appGridFormatter.dict(SysDictionary.TransportType)" />
          <el-table-column label="发票号" prop="invoiceNo" min-width="140" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="总毛重" prop="totalGrossWeight" width="75" align="right" />
          <el-table-column label="总净重" prop="totalNetWeight" width="75" align="right" />
          <el-table-column label="总纸箱" prop="totalCarton" width="75" align="right" />
          <el-table-column label="总体积" prop="totalVolume" width="75" align="right" />
          <el-table-column label="总价值" prop="totalValue" width="110" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="集装箱规格" prop="containerType" min-width="120" show-overflow-tooltip />
          <el-table-column label="集装箱数量" prop="containerQuantity" width="95" align="right" />
          <el-table-column label="装箱方式" prop="packingDescription" min-width="120" show-overflow-tooltip />
          <el-table-column label="装箱顺序" prop="packingSequence" width="85" align="right" />
          <el-table-column label="订舱箱型" prop="containerMode" width="85" align="center" :formatter="(_: ShipmentOrderDto, __: unknown, cell: string) => (cell === 'LCL' ? '拼箱' : cell === 'FCL' ? '整箱' : (cell ?? ''))" />
          <el-table-column label="预排箱号" prop="prePackingNo" width="95" show-overflow-tooltip />
          <el-table-column label="实际箱号" prop="actualPackingNo" width="95" show-overflow-tooltip />
          <el-table-column label="备注" prop="remark" min-width="90" show-overflow-tooltip />
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="requestCreator" height="350px" title="新建出运委托" width="600px">
    <app-editor-view :editor="requestCreator" show-logs @save="saveNewRequest">
      <el-form ref="CreateFormRef" :model="requestCreator.data" label-width="7em" @submit.prevent>
        <div class="gap-x-4 p-4 pr-8">
          <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="关联客户" prop="customerId">
            <customer-select-v2 v-model="requestCreator.data.customerId" placeholder="请选择客户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择往来账户' }]" label="往来账户" prop="sellerId">
            <company-select v-model="requestCreator.data.sellerId" placeholder="请选择往来账户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择货物类型' }]" label="货物类型" prop="deliveryType">
            <app-dict-select v-model="requestCreator.data.deliveryType" :dictionary="SysDictionary.DeliveryType" placeholder="请选择货物类型" class="w-full" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="requestCreator.isWriting" type="primary" @click="saveNewRequest">保存并进入编辑</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <shipment-order-edit v-if="!!id" :id="id" @deleted="backToList()" />
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import { Check, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { ShipmentOrderQuery } from '@/application/model/query/ShipmentOrderQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';

import ShipmentOrderEdit from '@/application/view/domain/delivery/ShipmentOrderEdit.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import notifier from '@/framework/util/Notifier.ts';
import { get } from '@vueuse/core';
import type { FormInstance } from 'element-plus';
import AppDateRange from '@/framework/component/AppDateRange.vue';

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
    sellerId: undefined as unknown as number,
    deliveryType: undefined,
  });
}

async function saveNewRequest() {
  await get(CreateFormRef)?.validate();
  try {
    requestCreator.startWriting();
    const saved = await shipmentOrderApi.save(requestCreator.data);
    requestCreator.close();
    notifier.messageSuccess('出运委托已保存');
    openById(saved.id!);
    await queryRequest();
  } finally {
    requestCreator.finishWriting();
  }
}

onBackToList(() => queryRequest());
onMounted(queryRequest);
</script>
