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
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.BulkShipmentOrderStatus" clearable />
        </app-grid-param>
        <app-grid-param label="船期" label-width="4em"> 
          <el-date-picker
            v-model="shipmentDateRange"
            end-placeholder="结束日期"
            range-separator="至"
            start-placeholder="开始日期"
            type="daterange"
            value-format="YYYY-MM-DD"
            single-panel
            @change="handleShipmentDateRangeChange"
          />
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: BulkShipmentOrderDto[]) => grid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="编号" prop="no" width="130" fixed="left" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentOrderStatus)" />
          <el-table-column label="出货日期" prop="shipmentDate" width="110" align="center">
            <template #default="{ row }">
              <span :class="getShipmentDateClass(row.shipmentDate)">
                {{ row.shipmentDate }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="出货账户" prop="companyVo.shortName" width="100" />
          <el-table-column label="国外买方" width="120">
            <template #default="{ row }">
              {{ row.overseasBuyerCompanyVo?.shortName ?? '-' }}
            </template>
          </el-table-column>
          <el-table-column label="客户" prop="customerVo.shortName" width="120" />
          <el-table-column label="出货线路" prop="businessMode" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.BusinessMode)" />
          <el-table-column label="发票号" prop="invoiceNo" width="130" />
          <el-table-column label="付款方式" prop="paymentMethod" width="100" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" />
          <el-table-column label="贸易条款" prop="incoterms" width="100" :formatter="appGridFormatter.dict(SysDictionary.Incoterms)" />
          <el-table-column label="订舱进展" prop="bookingProgress" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.BookingProgress)" />
          <el-table-column label="出口进展" prop="exportProgress" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.ExportProgress)" />
          <el-table-column label="关联订舱单" prop="bookingVo.no" width="130">
            <template #default="{ row }">{{ row.bookingVo?.no ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="关联出口单" prop="exportOrderVo.no" width="130">
            <template #default="{ row }">{{ row.exportOrderVo?.no ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" width="200" />
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="新建成衣走货单" width="1000px" height="800px" @close="creator.close()">
      <app-editor-view :editor="creator" show-logs @save="save">
        <div class="p-6">
          <div class="mb-6 p-4 bg-blue-50 rounded-lg">
            <div class="flex items-center gap-2 text-blue-700">
              <el-icon><InfoFilled /></el-icon>
              <span class="font-medium">提示：请依次填写以下信息，带 * 为必填项</span>
            </div>
          </div>

          <el-form ref="formRef" :model="creator.data" label-width="6em" @submit.prevent>
            <div class="space-y-6">
              <div class="border-l-4 border-green-500 pl-4">
                <div class="flex items-center gap-2 mb-3">
                  <span class="w-6 h-6 bg-green-500 text-white rounded-full flex items-center justify-center text-sm font-medium">1</span>
                  <span class="font-medium text-gray-700">填写走货信息</span>
                </div>
                <div class="space-y-4">
                  <el-form-item :rules="[{ required: true, message: '请选择出货账户' }]" label="出货账户" prop="companyId">
                    <company-select v-model="creator.data.companyId" />
                  </el-form-item>
                  <el-form-item label="国外买方" prop="overseasBuyerCompanyId">
                    <company-select v-model="creator.data.overseasBuyerCompanyId" clearable />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
                    <customer-select-v2 v-model="creator.data.customerId" />
                  </el-form-item>
                </div>
              </div>
            </div>
          </el-form>

          <div class="mt-6 text-center">
            <el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="save" :disabled="!creator.data.companyId">保存并进入编辑</el-button>
          </div>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>

  <bulk-shipment-order-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, InfoFilled, Plus, Search, RefreshLeft } from '@element-plus/icons-vue';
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
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import bulkShipmentOrderApi from '@/application/api/bulkShipmentOrderApi.ts';
import type { BulkShipmentOrderDto } from '@/application/model/dto/BulkShipmentOrderDto';
import type { BulkShipmentOrderQuery } from '@/application/model/query/BulkShipmentOrderQuery';
import BulkShipmentOrderEdit from '@/application/view/domain/delivery/BulkShipmentOrderEdit.vue';

const BUSINESS_MODE_CONFIG: Record<string, { buyerType: string; consigneeType: string }> = {
  OVERSEAS_BULK_DELIVERY: { buyerType: 'CUSTOMER', consigneeType: 'CUSTOMER' },
  DOMESTIC_BULK_EXPORT: { buyerType: 'COMPANY', consigneeType: 'CUSTOMER' },
};

const formRef = useTemplateRef<FormInstance>('formRef');
const grid = useDataGrid<BulkShipmentOrderDto>();
const params = useDataGridParams<BulkShipmentOrderQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const creator = useDataEditor<BulkShipmentOrderDto>();





const shipmentDateRange = ref<[string, string] | null>(null);

const handleShipmentDateRangeChange = (val: [string, string] | null) => {
  if (val) {
    params.query.shipmentDateFrom = val[0];
    params.query.shipmentDateTo = val[1];
  } else {
    params.query.shipmentDateFrom = undefined;
    params.query.shipmentDateTo = undefined;
  }
};

const getShipmentDateClass = (shipmentDate: string): string => {
  if (!shipmentDate) return '';

  const today = new Date();
  today.setHours(0, 0, 0, 0);

const shipmentD = new Date(shipmentDate);
  shipmentD.setHours(0, 0, 0, 0);
  const diffDays = Math.floor((shipmentD.getTime() - today.getTime()) / (1000 * 60 * 60 * 24));
  if (diffDays < 0) return 'text-red-600 font-bold';
  if (diffDays <= 3) return 'text-orange-500 font-bold';
  return '';
};

const getBuyerName = (row: BulkShipmentOrderDto): string => {
  if (row.overseasBuyerCompanyVo?.shortName) return row.overseasBuyerCompanyVo.shortName;
  if (row.customerVo?.shortName) return row.customerVo.shortName;
  return '-';
};

const getConsigneeName = (row: BulkShipmentOrderDto): string => {
  return row.customerVo?.shortName || '-';
};

const query = async (reset: boolean = false) => {
  try {
    if (reset) {
      params.reset();
      shipmentDateRange.value = null;
    }
    grid.startLoading();
    const result = await bulkShipmentOrderApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

function handleOpen(row: BulkShipmentOrderDto) {
  if (row?.id) openById(row.id);
}

function handleCreate() {
  creator.edit({
    companyId: undefined,
    overseasBuyerCompanyId: undefined,
    customerId: undefined,
  });
}

async function save() {
  await formRef.value?.validate();
  try {
    creator.startWriting();
    const saved = await bulkShipmentOrderApi.save(creator.data);
    creator.close();
    openById(saved.id!);
    await query();
    notifier.messageSuccess('成衣走货单已保存');
  } finally {
    creator.finishWriting();
  }
}

onBackToList(() => query());
onMounted(query);
</script>
