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
        <app-grid-param label="出货账户">
          <company-select v-model="params.query.companyId" clearable />
        </app-grid-param>
        <app-grid-param label="货物类型">
          <app-dict-select v-model="params.query.goodType" :dictionary="SysDictionary.DeliveryType" clearable />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.ShipmentBookingStatus" clearable />
        </app-grid-param>
        <app-grid-param label="计划入仓日期" label-width="6em">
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
        <app-grid-param label="计划交货日期" label-width="6em">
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
          <el-table-column label="出货账户" prop="companyVo.shortName" width="150" />
          <el-table-column label="货物类型" prop="goodType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
          <el-table-column label="发票号" prop="invoiceNos" width="180">
            <template #default="{ row }">
              <span>{{ row.invoiceNos?.join(', ') || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="运输方式" prop="transportType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.TransportType)" />
          <el-table-column label="起运港" prop="portOfLoading" width="100" :formatter="appGridFormatter.dict(BizDictionary.Port)" />
          <el-table-column label="目的港" prop="portOfDestination" width="100" :formatter="appGridFormatter.dict(BizDictionary.Port)" />
          <el-table-column label="计划入仓日期" prop="warehouseDate" width="120" align="center" />
          <el-table-column label="计划交货日期" prop="deliveryDate" width="120" align="center" />
          <el-table-column label="柜型" prop="containerType" width="80" />
          <el-table-column label="柜量" prop="containerQuantity" width="70" align="right" />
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

    <app-editor-window :editor="creator" title="新建订舱单" width="600px" height="450px" @close="creator.close()">
      <app-editor-view :editor="creator" show-logs @save="save">
        <el-form ref="formRef" :model="creator.data" label-width="8em" @submit.prevent>
          <div class="pt-4 pr-8">
            <el-steps :active="currentStep" align-center class="mb-6">
              <el-step title="选择出货类型" />
              <el-step title="填写基本信息" />
            </el-steps>

            <div v-show="currentStep === 0" class="space-y-4">
              <el-form-item :rules="[{ required: true, message: '请选择出货类型' }]" label="出货类型" prop="businessMode">
                <app-dict-select v-model="creator.data.businessMode" :dictionary="SysDictionary.BusinessMode" placeholder="请选择出货类型" @change="handleBusinessModeChange" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '请选择出货账户' }]" label="出货账户" prop="companyId">
                <company-select v-model="creator.data.companyId" placeholder="请选择出货账户" />
              </el-form-item>
              <div class="text-center mt-4">
                <el-button :disabled="!creator.data.businessMode || !creator.data.companyId" type="primary" @click="currentStep = 1">下一步</el-button>
              </div>
            </div>

            <div v-show="currentStep === 1" class="space-y-4">
              <el-form-item label="货物类型" prop="goodType">
                <app-dict-select v-model="creator.data.goodType" :dictionary="SysDictionary.DeliveryType" disabled />
              </el-form-item>
              <el-form-item label="发票号" prop="invoiceNos">
                <el-input v-model="invoiceNosInput" placeholder="多个发票号用逗号分隔" />
              </el-form-item>
              <div class="text-center mt-4 space-x-2">
                <el-button @click="currentStep = 0">上一步</el-button>
              </div>
            </div>
          </div>
        </el-form>
        <div v-if="currentStep === 1" class="text-center">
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
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { ShipmentBookingQuery } from '@/application/model/query/ShipmentBookingQuery';
import ShipmentBookingEdit from '@/application/view/domain/delivery/ShipmentBookingEdit.vue';

const formRef = useTemplateRef<FormInstance>('formRef');
const grid = useDataGrid<ShipmentBookingDto>();
const params = useDataGridParams<ShipmentBookingQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const creator = useDataEditor<ShipmentBookingDto>();
const currentStep = ref(0);

const warehouseDateRange = ref<[string, string] | null>(null);
const deliveryDateRange = ref<[string, string] | null>(null);

const invoiceNosInput = ref('');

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
  currentStep.value = 0;
  invoiceNosInput.value = '';
  creator.edit({
    businessMode: undefined,
    companyId: undefined,
    goodType: undefined,
    invoiceNos: [],
  });
}

const handleBusinessModeChange = (value: string | undefined) => {
  if (!value) return;
  if (value === 'SELF') {
    creator.data.goodType = 'PRODUCT';
  } else if (value === 'TRADE') {
    creator.data.goodType = 'MATERIAL';
  }
};

async function save() {
  await formRef.value?.validate();
  try {
    creator.startWriting();
    creator.data.invoiceNos = invoiceNosInput.value ? invoiceNosInput.value.split(',').map(s => s.trim()).filter(s => s) : [];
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
