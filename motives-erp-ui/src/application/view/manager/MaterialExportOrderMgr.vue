<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #title>
        <span class="font-medium">物料出口单</span>
      </template>
      <template #form>
        <app-grid-param label="出口单号"><el-input v-model="params.query.no" clearable placeholder="出口单号" /></app-grid-param>
        <app-grid-param label="卖方"><company-select v-model="params.query.companyId" clearable placeholder="全部" /></app-grid-param>
        <app-grid-param label="业务类型"><app-dict-select v-model="params.query.businessMode" :dictionary="materialBusinessModeDict" clearable placeholder="全部" /></app-grid-param>
        <app-grid-param label="状态"><app-dict-select v-model="params.query.status" :dictionary="SysDictionary.MaterialExportOrderStatus" clearable placeholder="全部" /></app-grid-param>
      </template>
      <template #buttons>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-click="handleOpen">
          <el-table-column label="编号" prop="no" width="140" fixed="left"><template #default="{ row }"><el-link type="primary" :underline="false">{{ row.no }}</el-link></template></el-table-column>
          <el-table-column label="发票号" prop="invoiceNo" width="120" />
          <el-table-column label="装柜号" prop="loadingNo" width="120" />
          <el-table-column label="卖方" prop="companyVo.shortName" width="120" />
          <el-table-column label="业务类型" width="120"><template #default="{ row }"><app-dict-render :dictionary="SysDictionary.BusinessMode" :value="row.businessMode" /></template></el-table-column>
          <el-table-column label="出货日期" prop="shipmentDate" width="100" />
          <el-table-column label="订舱进展" width="100"><template #default="{ row }"><app-dict-render :dictionary="SysDictionary.BookingProgress" :value="row.bookingProgress" /></template></el-table-column>
          <el-table-column label="状态" width="100"><template #default="{ row }"><app-dict-render :dictionary="SysDictionary.MaterialExportOrderStatus" :value="row.status" /></template></el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="新建物料出口单" width="1000px" height="800px" @close="creator.close()">
      <app-editor-view :editor="creator" show-logs @save="save">
        <div class="p-6">
          <div class="mb-6 p-4 bg-blue-50 rounded-lg"><div class="flex items-center gap-2 text-blue-700"><el-icon><InfoFilled /></el-icon><span class="font-medium">提示：请依次填写以下信息，带 * 为必填项</span></div></div>
          <el-form ref="formRef" :model="creator.data" label-width="6em" @submit.prevent>
            <div class="space-y-6">
              <div class="border-l-4 border-blue-500 pl-4">
                <div class="flex items-center gap-2 mb-3"><span class="w-6 h-6 bg-blue-500 text-white rounded-full flex items-center justify-center text-sm font-medium">1</span><span class="font-medium text-gray-700">选择出货类型</span></div>
                <el-form-item :rules="[{ required: true, message: '请选择出货类型' }]" label="出货类型" prop="businessMode"><app-dict-select v-model="creator.data.businessMode" :dictionary="materialBusinessModeDict" @change="onBusinessModeChange" /></el-form-item>
              </div>
              <div class="border-l-4 border-green-500 pl-4">
                <div class="flex items-center gap-2 mb-3"><span class="w-6 h-6 bg-green-500 text-white rounded-full flex items-center justify-center text-sm font-medium">2</span><span class="font-medium text-gray-700">填写交易主体</span></div>
                <div class="space-y-4">
                  <el-form-item :rules="[{ required: true, message: '请选择卖方' }]" label="出货账户" prop="companyId"><company-select v-model="creator.data.companyId" /></el-form-item>
                  <div class="border-t pt-4"><div class="text-sm text-gray-500 mb-2">买方信息</div>
                    <div class="grid grid-cols-4">
                      <el-form-item label="买方类型" prop="buyerType"><app-dict-select v-model="creator.data.buyerType" :dictionary="SysDictionary.BuyerType" disabled /></el-form-item>
                      <el-form-item :rules="[{ required: derivedBuyerType === BusinessModeKeys.CUSTOMER, message: '请选择买方客户' }]" label="买方客户" prop="buyerCustomerId"><customer-select-v2 v-model="creator.data.buyerCustomerId" :disabled="!creator.data.businessMode || derivedBuyerType !== BusinessModeKeys.CUSTOMER" /></el-form-item>
                      <el-form-item :rules="[{ required: derivedBuyerType === BusinessModeKeys.COMPANY, message: '请选择买方主体' }]" label="买方主体" prop="buyerCompanyId"><company-select v-model="creator.data.buyerCompanyId" :disabled="!creator.data.businessMode || derivedBuyerType !== BusinessModeKeys.COMPANY" /></el-form-item>
                      <el-form-item :rules="[{ required: derivedBuyerType === BusinessModeKeys.FACTORY, message: '请选择买方工厂' }]" label="买方工厂" prop="buyerFactoryId"><factory-select-v2 v-model="creator.data.buyerFactoryId" :disabled="!creator.data.businessMode || derivedBuyerType !== BusinessModeKeys.FACTORY" /></el-form-item>
                    </div>
                  </div>
                  <div class="border-t pt-4"><div class="text-sm text-gray-500 mb-2">收货方信息</div>
                    <div class="grid grid-cols-4">
                      <el-form-item label="收货方类型" prop="consigneeType"><app-dict-select v-model="creator.data.consigneeType" :dictionary="SysDictionary.ConsigneeType" disabled /></el-form-item>
                      <el-form-item :rules="[{ required: derivedConsigneeType === BusinessModeKeys.CUSTOMER, message: '请选择收货客户' }]" label="收货客户" prop="consigneeCustomerId"><customer-select-v2 v-model="creator.data.consigneeCustomerId" :disabled="!creator.data.businessMode || derivedConsigneeType !== BusinessModeKeys.CUSTOMER" /></el-form-item>
                      <el-form-item :rules="[{ required: derivedConsigneeType === BusinessModeKeys.FACTORY, message: '请选择收货工厂' }]" label="收货工厂" prop="consigneeFactoryId"><factory-select-v2 v-model="creator.data.consigneeFactoryId" :disabled="!creator.data.businessMode || derivedConsigneeType !== BusinessModeKeys.FACTORY" /></el-form-item>
                    </div>
                  </div>
                  <div class="border-t pt-4"><div class="text-sm text-gray-500 mb-2">最终客户信息</div>
                    <div class="grid grid-cols-4"><el-form-item label="最终客户" prop="finalCustomerId"><customer-select-v2 v-model="creator.data.finalCustomerId" /></el-form-item></div>
                  </div>
                </div>
              </div>
            </div>
          </el-form>
          <div class="mt-6 text-center"><el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="save" :disabled="!creator.data.businessMode">保存并进入编辑</el-button></div>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>
  <material-export-order-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { computed, onMounted, useTemplateRef } from 'vue';
import { Check, InfoFilled, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import { Dictionary } from '@/framework/util/Dictionary.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BusinessMode from '@/application/model/enums/BusinessMode.ts';
import MaterialExportOrderEdit from '@/application/view/domain/delivery/MaterialExportOrderEdit.vue';
import materialExportOrderApi from '@/application/api/materialExportOrderApi.ts';
import type { MaterialExportOrderDto } from '@/application/model/dto/MaterialExportOrderDto';
import type { ShipmentOrderQuery } from '@/application/model/query/ShipmentOrderQuery';
import notifier from '@/framework/util/Notifier.ts';

// 物料出口单的两种业务模式配置
const PRODUCTION_MODE = BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION.name;
const SALE_MODE = BusinessMode.MATERIAL_EXPORT_FOR_SALE.name;

// 仅物料线可用的业务模式字典
const materialBusinessModeDict = Dictionary.fromEntries(
  SysDictionary.BusinessMode.entries.filter(
    (item: { code: string }) => item.code === PRODUCTION_MODE || item.code === SALE_MODE
  )
);
// 买家/收货方类型键常量
const BusinessModeKeys = { CUSTOMER: 'CUSTOMER', COMPANY: 'COMPANY', FACTORY: 'FACTORY' };

const CONFIG: Record<string, { buyerType: string; consigneeType: string }> = {
  [PRODUCTION_MODE]: { buyerType: BusinessModeKeys.COMPANY, consigneeType: BusinessModeKeys.FACTORY },
  [SALE_MODE]: { buyerType: BusinessModeKeys.CUSTOMER, consigneeType: BusinessModeKeys.CUSTOMER },
};

const formRef = useTemplateRef<FormInstance>('formRef');
const { id, backToList, openById, onBackToList } = useOpenById();
const grid = useDataGrid<MaterialExportOrderDto>();
const params = useDataGridParams<ShipmentOrderQuery>({});
const creator = useDataEditor<MaterialExportOrderDto>();

const derivedBuyerType = computed(() => { const mode = creator.data?.businessMode; return mode ? CONFIG[mode]?.buyerType : undefined; });
const derivedConsigneeType = computed(() => { const mode = creator.data?.businessMode; return mode ? CONFIG[mode]?.consigneeType : undefined; });
const onBusinessModeChange = (mode: string) => {
  if (!mode) return;
  const c = CONFIG[mode];
  if (c) {
    creator.data.buyerType = c.buyerType;
    creator.data.consigneeType = c.consigneeType;
    creator.data.buyerCustomerId = undefined;
    creator.data.buyerCompanyId = undefined;
    creator.data.buyerFactoryId = undefined;
    creator.data.consigneeCustomerId = undefined;
    creator.data.consigneeFactoryId = undefined;
    creator.data.finalCustomerId = undefined;
  }
};

async function query(reset = false) {
  try {
    if (reset) params.reset();
    grid.startLoading();
    grid.updatePage(await materialExportOrderApi.query(params.query, grid.pagination));
  } finally {
    grid.finishLoading();
  }
}
function handleOpen(row: MaterialExportOrderDto) { if (row?.id) openById(row.id); }
function handleCreate() { creator.edit({ businessMode: undefined, companyId: undefined, buyerType: undefined, buyerCustomerId: undefined, buyerCompanyId: undefined, buyerFactoryId: undefined, consigneeType: undefined, consigneeCustomerId: undefined, consigneeFactoryId: undefined, finalCustomerId: undefined }); }
async function save() {
  await formRef.value?.validate();
  try {
    creator.startWriting();
    const saved = await materialExportOrderApi.save(creator.data);
    creator.close();
    openById(saved.id!);
    await query();
    notifier.messageSuccess('物料出口单已保存');
  } finally {
    creator.finishWriting();
  }
}
onBackToList(() => query());
onMounted(query);
</script>
