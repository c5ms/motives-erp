<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #form>
        <app-grid-param label="编号">
          <el-input v-model="params.query.no" clearable />
        </app-grid-param>
        <app-grid-param label="进舱编号">
          <el-input v-model="params.query.loadingNo" clearable />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId" clearable />
        </app-grid-param>
        <app-grid-param label="货物类型">
          <app-dict-select v-model="params.query.goodType" :dictionary="SysDictionary.DeliveryType" clearable />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.ShipmentOrderStatus" clearable />
        </app-grid-param>
        <app-grid-param label="走货船期">
          <el-date-picker
            v-model="deliveryDateRange"
            end-placeholder="结束日期"
            range-separator="至"
            start-placeholder="开始日期"
            type="daterange"
            value-format="YYYY-MM-DD"
            @change="handleDeliveryDateRangeChange"
          />
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: ShipmentOrderDto[]) => grid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="编号" prop="no" width="130" fixed="left" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="客户" prop="customer.shortName" width="150" />
          <el-table-column label="走货发票号" prop="invoiceNo" width="150" />
          <el-table-column label="货物类型" prop="goodType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
          <el-table-column label="状态" prop="status" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)" effect="dark">
                {{ SysDictionary.ShipmentOrderStatus.findLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="走货船期" prop="deliveryDate" width="110" align="center">
            <template #default="{ row }">
              <span :class="getDeliveryDateClass(row.deliveryDate)">
                {{ row.deliveryDate }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="进舱编号" prop="loadingNo" width="150" />
          <el-table-column label="启运港" prop="portOfLoading" width="100" :formatter="appGridFormatter.dict(BizDictionary.Port)" />
          <el-table-column label="目的港" prop="portOfDestination" width="100" :formatter="appGridFormatter.dict(BizDictionary.Port)" />
          <el-table-column label="运输方式" prop="transportType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.TransportType)" />
          <el-table-column label="发货人" prop="shipper" width="150" />
          <el-table-column label="收货人" prop="consignee" width="150" />
          <el-table-column label="箱型" prop="containerType" width="80" />
          <el-table-column label="箱量" prop="containerQuantity" width="70" align="right" />
          <el-table-column label="收料工厂" prop="receiveFactory.name" width="120" />
          <el-table-column label="备注" prop="remark" width="200" />
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="新建出货单" width="600px" @close="creator.close()">
      <app-editor-view :editor="creator" show-logs @save="save">
        <el-form ref="formRef" :model="creator.data" label-width="6em" @submit.prevent>
          <div class="grid grid-cols-2 gap-x-4 pt-4 pr-8">
            <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
              <customer-select-v2 v-model="creator.data.customerId" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择货物类型' }]" label="货物类型" prop="goodType">
              <app-dict-select v-model="creator.data.goodType" :dictionary="SysDictionary.DeliveryType" />
            </el-form-item>
            <el-form-item class="col-span-2" :rules="[{ required: true, message: '请输入走货发票号' }]" label="走货发票号" prop="invoiceNo">
              <el-input v-model="creator.data.invoiceNo" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择走货船期' }]" label="走货船期" prop="deliveryDate">
              <el-date-picker v-model="creator.data.deliveryDate" type="date" value-format="YYYY-MM-DD" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择收料工厂' }]" label="收料工厂" prop="receiveFactoryId">
              <factory-select-v2 v-model="creator.data.receiveFactoryId" />
            </el-form-item>
          </div>
        </el-form>
        <div class="text-center">
          <el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="save">保存并进入编辑</el-button>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>

  <shipment-order-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Plus, Search, RefreshLeft } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import ShipmentOrderStatus from '@/application/model/enums/ShipmentOrderStatus.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { ShipmentOrderQuery } from '@/application/model/query/ShipmentOrderQuery';
import ShipmentOrderEdit from '@/application/view/domain/delivery/ShipmentOrderEdit.vue';

const formRef = useTemplateRef<FormInstance>('formRef');
const grid = useDataGrid<ShipmentOrderDto>();
const params = useDataGridParams<ShipmentOrderQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const creator = useDataEditor<ShipmentOrderDto>();

const deliveryDateRange = ref<[string, string] | null>(null);

const handleDeliveryDateRangeChange = (val: [string, string] | null) => {
  if (val) {
    params.query.deliveryDateFrom = val[0];
    params.query.deliveryDateTo = val[1];
  } else {
    params.query.deliveryDateFrom = undefined;
    params.query.deliveryDateTo = undefined;
  }
};

const getStatusTagType = (status: string): 'warning' | 'success' | 'info' | '' => {
  if (status === ShipmentOrderStatus.PENDING_BOOKING.name) return 'warning';
  if (status === ShipmentOrderStatus.BOOKED.name) return 'success';
  if (status === ShipmentOrderStatus.SHIPPED.name) return 'info';
  return '';
};

const getDeliveryDateClass = (deliveryDate: string): string => {
  if (!deliveryDate) return '';
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const delivery = new Date(deliveryDate);
  delivery.setHours(0, 0, 0, 0);
  const diffDays = Math.floor((delivery.getTime() - today.getTime()) / (1000 * 60 * 60 * 24));
  if (diffDays < 0) return 'text-red-600 font-bold';
  if (diffDays <= 3) return 'text-orange-500 font-bold';
  return '';
};

const query = async (reset: boolean = false) => {
  try {
    if (reset) {
      params.reset();
      deliveryDateRange.value = null;
    }
    grid.startLoading();
    const result = await shipmentOrderApi.query(params.query, grid.page);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

function handleOpen(row: ShipmentOrderDto) {
  if (row?.id) openById(row.id);
}

function handleCreate() {
  creator.edit({
    customerId: undefined,
    goodType: undefined,
    invoiceNo: undefined,
    deliveryDate: undefined,
    receiveFactoryId: undefined,
  });
}

async function save() {
  await formRef.value?.validate();
  try {
    creator.startWriting();
    const saved = await shipmentOrderApi.save(creator.data);
    creator.close();
    openById(saved.id!);
    await query();
    notifier.messageSuccess('出货单已保存');
  } finally {
    creator.finishWriting();
  }
}

onBackToList(() => query());
onMounted(query);
</script>
