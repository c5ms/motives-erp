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
        <app-grid-param label="买方类型">
          <app-dict-select v-model="params.query.buyerType" :dictionary="SysDictionary.BuyerType" clearable />
        </app-grid-param>
        <app-grid-param label="收货方类型">
          <app-dict-select v-model="params.query.consigneeType" :dictionary="SysDictionary.ConsigneeType" clearable />
        </app-grid-param>
        <app-grid-param label="货物类型">
          <app-dict-select v-model="params.query.goodType" :dictionary="SysDictionary.DeliveryType" clearable />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.ShipmentOrderStatus" clearable />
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
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: ShipmentOrderDto[]) => grid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="编号" prop="no" width="130" fixed="left" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ShipmentOrderStatus)" />
          <el-table-column label="出货日期" prop="shipmentDate" width="110" align="center">
            <template #default="{ row }">
              <span :class="getShipmentDateClass(row.shipmentDate)">
                {{ row.shipmentDate }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="出货账户" prop="companyVo.shortName" width="100" />
          <el-table-column label="买方类型" prop="buyerType" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.BuyerType)" />
          <el-table-column label="买方" width="100">
            <template #default="{ row }">
              <span>{{ getBuyerName(row) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="收货方类型" prop="consigneeType" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ConsigneeType)" />
          <el-table-column label="收货方" width="150">
            <template #default="{ row }">
              <span>{{ getConsigneeName(row) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="最终客户" prop="finalCustomerVo.shortName" width="150">
            <template #default="{ row }">
              <span>{{ row.finalCustomerVo?.shortName ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出货类型" prop="businessMode" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.BusinessMode)" />
          <el-table-column label="货物类型" prop="goodType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
          <el-table-column label="走货发票号" prop="invoiceNo" width="150" />
          <el-table-column label="付款方式" prop="paymentMethod" width="100" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" />
          <el-table-column label="贸易条款" prop="incoterms" width="100" :formatter="appGridFormatter.dict(SysDictionary.Incoterms)" />
          <el-table-column label="订舱进展" prop="bookingProgress" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.BookingProgress)" />
          <el-table-column label="出口进展" prop="exportProgress" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.ExportProgress)" />
          <el-table-column label="关联订舱单" prop="bookingVo.no" width="130">
            <template #default="{ row }">
              {{ row.bookingVo?.no ?? '-' }}
            </template>
          </el-table-column>
          <el-table-column label="关联出口单" prop="exportOrderVo.no" width="130">
            <template #default="{ row }">
              {{ row.exportOrderVo?.no ?? '-' }}
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" width="200" />
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="新建出货单" width="1000px" height="800px" @close="creator.close()">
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
              <div class="border-l-4 border-blue-500 pl-4">
                <div class="flex items-center gap-2 mb-3">
                  <span class="w-6 h-6 bg-blue-500 text-white rounded-full flex items-center justify-center text-sm font-medium">1</span>
                  <span class="font-medium text-gray-700">选择出货类型</span>
                </div>
                <el-form-item :rules="[{ required: true, message: '请选择出货类型' }]" label="出货类型" prop="businessMode">
                  <app-dict-select v-model="creator.data.businessMode" :dictionary="SysDictionary.BusinessMode" @change="onBusinessModeChange" />
                </el-form-item>
              </div>

              <div class="border-l-4 border-green-500 pl-4">
                <div class="flex items-center gap-2 mb-3">
                  <span class="w-6 h-6 bg-green-500 text-white rounded-full flex items-center justify-center text-sm font-medium">2</span>
                  <span class="font-medium text-gray-700">填写交易主体</span>
                </div>
                <div class="space-y-4">
                  <el-form-item  :rules="[{ required: true, message: '请选择卖方' }]" label="出货账户" prop="companyId">
                    <company-select v-model="creator.data.companyId" />
                  </el-form-item>

                  <div class="border-t pt-4">
                    <div class="text-sm text-gray-500 mb-2">买方信息</div>
                    <div class="grid grid-cols-4 ">
                      <el-form-item label="买方类型" prop="buyerType">
                        <app-dict-select v-model="creator.data.buyerType" :dictionary="SysDictionary.BuyerType" disabled />
                      </el-form-item>
                      <el-form-item :rules="[{ required: derivedBuyerType === 'CUSTOMER', message: '请选择买方客户' }]" label="买方客户" prop="buyerCustomerId">
                        <customer-select-v2 v-model="creator.data.buyerCustomerId" :disabled="!creator.data.businessMode || derivedBuyerType !== 'CUSTOMER'" />
                      </el-form-item>
                      <el-form-item :rules="[{ required: derivedBuyerType === 'COMPANY', message: '请选择买方主体' }]" label="买方主体" prop="buyerCompanyId">
                        <company-select v-model="creator.data.buyerCompanyId" :disabled="!creator.data.businessMode || derivedBuyerType !== 'COMPANY'" />
                      </el-form-item>
                      <el-form-item :rules="[{ required: derivedBuyerType === 'FACTORY', message: '请选择买方工厂' }]" label="买方工厂" prop="buyerFactoryId">
                        <factory-select-v2 v-model="creator.data.buyerFactoryId" :disabled="!creator.data.businessMode || derivedBuyerType !== 'FACTORY'" />
                      </el-form-item>
                    </div>
                  </div>

                  <div class="border-t pt-4">
                    <div class="text-sm text-gray-500 mb-2">收货方信息</div>
                    <div class="grid grid-cols-4 ">
                      <el-form-item label="收货方类型" prop="consigneeType">
                        <app-dict-select v-model="creator.data.consigneeType" :dictionary="SysDictionary.ConsigneeType" disabled />
                      </el-form-item>
                      <el-form-item :rules="[{ required: derivedConsigneeType === 'CUSTOMER', message: '请选择收货客户' }]" label="收货客户" prop="consigneeCustomerId">
                        <customer-select-v2 v-model="creator.data.consigneeCustomerId" :disabled="!creator.data.businessMode || derivedConsigneeType !== 'CUSTOMER'" />
                      </el-form-item>
                      <el-form-item :rules="[{ required: derivedConsigneeType === 'FACTORY', message: '请选择收货工厂' }]" label="收货工厂" prop="consigneeFactoryId">
                        <factory-select-v2 v-model="creator.data.consigneeFactoryId" :disabled="!creator.data.businessMode || derivedConsigneeType !== 'FACTORY'" />
                      </el-form-item>
                    </div>
                  </div>

                  <div  class="border-t pt-4">
                    <div class="text-sm text-gray-500 mb-2">最终客户信息</div>
                    <div class="grid grid-cols-4 ">
                      <el-form-item :rules="[{ required: true, message: '请选择最终客户' }]" label="最终客户" prop="finalCustomerId">
                        <customer-select-v2 v-model="creator.data.finalCustomerId" />
                      </el-form-item>
                    </div>
                  </div>
                </div>
              </div>

              <div class="border-l-4 border-orange-500 pl-4">
                <div class="flex items-center gap-2 mb-3">
                  <span class="w-6 h-6 bg-orange-500 text-white rounded-full flex items-center justify-center text-sm font-medium">3</span>
                  <span class="font-medium text-gray-700">填写货物信息</span>
                </div>
                <div class="grid grid-cols-2 gap-x-2">
                  <el-form-item label="货物类型" prop="goodType">
                    <app-dict-select v-model="creator.data.goodType" :dictionary="SysDictionary.DeliveryType" disabled />
                  </el-form-item>
                </div>
              </div>
            </div>
          </el-form>

          <div class="mt-6 text-center">
            <el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="save" :disabled="!creator.data.businessMode">保存并进入编辑</el-button>
          </div>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>

  <shipment-order-edit v-if="id" :id="id" @deleted="backToList" />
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
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { ShipmentOrderQuery } from '@/application/model/query/ShipmentOrderQuery';
import ShipmentOrderEdit from '@/application/view/domain/delivery/ShipmentOrderEdit.vue';
import BusinessMode from '@/application/model/enums/BusinessMode.ts';

const BUSINESS_MODE_CONFIG: Record<string, { goodType: string; buyerType: string; consigneeType: string }> = {
  MATERIAL_EXPORT_FOR_PRODUCTION: { goodType: 'MATERIAL', buyerType: 'COMPANY', consigneeType: 'FACTORY' },
  MATERIAL_EXPORT_FOR_SALE: { goodType: 'MATERIAL', buyerType: 'CUSTOMER', consigneeType: 'CUSTOMER' },
  OVERSEAS_BULK_DELIVERY: { goodType: 'BULK', buyerType: 'CUSTOMER', consigneeType: 'CUSTOMER' },
  DOMESTIC_BULK_EXPORT: { goodType: 'BULK', buyerType: 'COMPANY', consigneeType: 'CUSTOMER' },
};

const formRef = useTemplateRef<FormInstance>('formRef');
const grid = useDataGrid<ShipmentOrderDto>();
const params = useDataGridParams<ShipmentOrderQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const creator = useDataEditor<ShipmentOrderDto>();

const derivedBuyerType = computed(() => {
  const mode = creator.data?.businessMode;
  return mode ? BUSINESS_MODE_CONFIG[mode]?.buyerType : undefined;
});

const derivedConsigneeType = computed(() => {
  const mode = creator.data?.businessMode;
  return mode ? BUSINESS_MODE_CONFIG[mode]?.consigneeType : undefined;
});

const onBusinessModeChange = (mode: string) => {
  if (!mode) return;
  const config = BUSINESS_MODE_CONFIG[mode];
  if (config) {
    creator.data.goodType = config.goodType;
    creator.data.buyerType = config.buyerType;
    creator.data.consigneeType = config.consigneeType;
    creator.data.buyerCustomerId = undefined;
    creator.data.buyerCompanyId = undefined;
    creator.data.buyerFactoryId = undefined;
    creator.data.consigneeCustomerId = undefined;
    creator.data.consigneeFactoryId = undefined;
  }
};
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

const getBuyerName = (row: ShipmentOrderDto): string => {
  if (!row.buyerType) return '-';
  if (row.buyerType === 'CUSTOMER') return row.buyerCustomerVo?.shortName || '-';
  if (row.buyerType === 'COMPANY') return row.buyerCompanyVo?.shortName || '-';
  if (row.buyerType === 'FACTORY') return row.buyerFactoryVo?.shortName || '-';
  return '-';
};

const getConsigneeName = (row: ShipmentOrderDto): string => {
  if (!row.consigneeType) return '-';
  if (row.consigneeType === 'CUSTOMER') return row.consigneeCustomerVo?.shortName || '-';
  if (row.consigneeType === 'FACTORY') return row.consigneeFactoryVo?.shortName || '-';
  return '-';
};

const query = async (reset: boolean = false) => {
  try {
    if (reset) {
      params.reset();
      shipmentDateRange.value = null;
    }
    grid.startLoading();
    const result = await shipmentOrderApi.query(params.query, grid.pagination);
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
    businessMode: undefined,
    companyId: undefined,
    buyerType: undefined,
    buyerCustomerId: undefined,
    buyerCompanyId: undefined,
    consigneeType: undefined,
    consigneeCustomerId: undefined,
    consigneeFactoryId: undefined,
    finalCustomerId: undefined,
    goodType: undefined,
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
