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
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId" clearable />
        </app-grid-param>
        <app-grid-param label="货物类型">
          <app-dict-select v-model="params.query.goodType" :dictionary="SysDictionary.DeliveryType" clearable />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.ShipmentBookingStatus" clearable />
        </app-grid-param>
        <app-grid-param label="到仓日期" label-width="4em">
          <el-date-picker
            v-model="warehouseDateRange"
            end-placeholder="结束日期"
            range-separator="至"
            start-placeholder="开始日期"
            type="daterange"
            value-format="YYYY-MM-DD"
            single-panel
            @change="handleWarehouseDateRangeChange"
          />
        </app-grid-param>
        <app-grid-param label="交货日期" label-width="4em">
          <el-date-picker
            v-model="deliveryDateRange"
            end-placeholder="结束日期"
            range-separator="至"
            start-placeholder="开始日期"
            type="daterange"
            value-format="YYYY-MM-DD"
            single-panel
            @change="handleDeliveryDateRangeChange"
          />
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: ShipmentBookingDto[]) => grid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="编号" prop="no" width="130" fixed="left" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ShipmentBookingStatus)" />
          <el-table-column label="客户" prop="customerVo.shortName" width="150" />
          <el-table-column label="货物类型" prop="goodType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
          <el-table-column label="发票号" prop="invoiceNos" width="180">
            <template #default="{ row }">
              <span>{{ row.invoiceNos?.join(', ') || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="运输方式" prop="transportType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.TransportType)" />
          <el-table-column label="启运港" prop="portOfLoading" width="100" :formatter="appGridFormatter.dict(BizDictionary.Port)" />
          <el-table-column label="目的港" prop="portOfDestination" width="100" :formatter="appGridFormatter.dict(BizDictionary.Port)" />
          <el-table-column label="到仓日期" prop="warehouseDate" width="110" align="center" />
          <el-table-column label="交货日期" prop="deliveryDate" width="110" align="center" />
          <el-table-column label="箱型" prop="containerType" width="80" />
          <el-table-column label="箱量" prop="containerQuantity" width="70" align="right" />
          <el-table-column label="预计件数" prop="totalEstimatedQty" width="90" align="right" />
          <el-table-column label="预计重量" prop="totalEstimatedWeight" width="100" align="right">
            <template #default="{ row }">
              <span>{{ row.totalEstimatedWeight ?? '-' }} KG</span>
            </template>
          </el-table-column>
          <el-table-column label="预计体积" prop="totalEstimatedVolume" width="100" align="right">
            <template #default="{ row }">
              <span>{{ row.totalEstimatedVolume ?? '-' }} CBM</span>
            </template>
          </el-table-column>
          <el-table-column label="关联出运单数" width="110" align="center">
            <template #default="{ row }">
              <span v-if="row.shipmentOrders?.length" class="text-blue-600 cursor-pointer hover:underline" @click="handleOpen(row)">{{ row.shipmentOrders.length }}</span>
              <span v-else>0</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" width="200" />
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="新建订舱单" width="600px" height="400px" @close="creator.close()">
      <app-editor-view :editor="creator" show-logs @save="save">
        <el-form ref="formRef" :model="creator.data" label-width="8em" @submit.prevent>
          <div class="pt-4 pr-8">
            <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
              <customer-select-v2 v-model="creator.data.customerId" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择货物类型' }]" label="货物类型" prop="goodType">
              <app-dict-select v-model="creator.data.goodType" :dictionary="SysDictionary.DeliveryType" />
            </el-form-item>
            <el-form-item label="品名中文" prop="productName">
              <el-input v-model="creator.data.productName" />
            </el-form-item>
            <el-form-item label="品名外文" prop="productNameEn">
              <el-input v-model="creator.data.productNameEn" />
            </el-form-item>
          </div>
        </el-form>
        <div class="text-center">
          <el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="save">保存并进入编辑</el-button>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>

  <shipment-booking-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef } from 'vue';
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
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { ShipmentBookingQuery } from '@/application/model/query/ShipmentBookingQuery';
import ShipmentBookingEdit from '@/application/view/domain/delivery/ShipmentBookingEdit.vue';

const formRef = useTemplateRef<FormInstance>('formRef');
const grid = useDataGrid<ShipmentBookingDto>();
const params = useDataGridParams<ShipmentBookingQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const creator = useDataEditor<ShipmentBookingDto>();

const warehouseDateRange = ref<[string, string] | null>(null);
const deliveryDateRange = ref<[string, string] | null>(null);

const handleWarehouseDateRangeChange = (val: [string, string] | null) => {
  if (val) {
    params.query.warehouseDateFrom = val[0];
    params.query.warehouseDateTo = val[1];
  } else {
    params.query.warehouseDateFrom = undefined;
    params.query.warehouseDateTo = undefined;
  }
};

const handleDeliveryDateRangeChange = (val: [string, string] | null) => {
  if (val) {
    params.query.deliveryDateFrom = val[0];
    params.query.deliveryDateTo = val[1];
  } else {
    params.query.deliveryDateFrom = undefined;
    params.query.deliveryDateTo = undefined;
  }
};

const query = async (reset: boolean = false) => {
  try {
    if (reset) {
      params.reset();
      warehouseDateRange.value = null;
      deliveryDateRange.value = null;
    }
    grid.startLoading();
    const result = await shipmentBookingApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

function handleOpen(row: ShipmentBookingDto) {
  if (row?.id) openById(row.id);
}

function handleCreate() {
  creator.edit({
    customerId: undefined,
    goodType: undefined,
    productName: undefined,
    productNameEn: undefined,
  });
}

async function save() {
  await formRef.value?.validate();
  try {
    creator.startWriting();
    const saved = await shipmentBookingApi.save(creator.data);
    creator.close();
    openById(saved.id!);
    await query();
    notifier.messageSuccess('订舱单已保存');
  } finally {
    creator.finishWriting();
  }
}

onBackToList(() => query());
onMounted(query);
</script>