<template>
  <app-page>
    <div class="query-section bg-white rounded-lg border border-gray-200 p-5 mb-6">
      <div class="flex flex-wrap items-end gap-4 mb-4">
        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-20">付款月份</label>
          <el-date-picker v-model="queryParams.paymentMonthStart" clearable placeholder="开始月份" type="month" value-format="YYYY-MM" class="w-36" />
          <span class="text-gray-400 text-sm">至</span>
          <el-date-picker v-model="queryParams.paymentMonthEnd" clearable placeholder="结束月份" type="month" value-format="YYYY-MM" class="w-36" />
        </div>

        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-20">归属部门</label>
          <dept-select v-model="queryParams.deptId" clearable placeholder="全部" class="w-60" />
        </div>

        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-20">归属客户</label>
          <customer-select-v2 v-model="queryParams.ownedCustomerId" clearable placeholder="全部" class="w-60" />
        </div>

        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-20">收款方供应商</label>
          <supplier-select-v2 v-model="queryParams.supplierId" clearable placeholder="全部" class="w-60" />
        </div>

        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-20">费用类型</label>
          <app-dict-select v-model="queryParams.feeType" :dictionary="feeTypeDict" clearable placeholder="全部" class="w-60" />
        </div>
      </div>

      <div class="flex gap-2">
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" @click="resetQuery()">重置</el-button>
      </div>
    </div>

    <div class="summary-section mb-6" v-loading="isLoading">
      <el-table :data="supplierSummary" border size="small">
        <el-table-column label="供应商" prop="supplierName" width="180" fixed="left" />
        <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(bizDictionary.Currency)" />
        <el-table-column label="总金额" prop="totalAmount" width="140" align="right">
          <template #default="{ row }">{{ formatMoney(row.totalAmount, row.currency) }}</template>
        </el-table-column>
        <el-table-column label="占比" prop="percentage" width="100" align="center">
          <template #default="{ row }">{{ row.percentage ? row.percentage.toFixed(2) + '%' : '-' }}</template>
        </el-table-column>
      </el-table>
    </div>

    <div class="detail-section bg-white rounded-lg border border-gray-200 p-4 flex-1 overflow-hidden" v-loading="isLoading">
      <el-table :data="reportItems" border height="100%" highlight-current-row row-key="paymentMonth-deptId-customerId-supplierId-currency" show-overflow-tooltip size="small">
        <el-table-column label="付款月份" prop="paymentMonth" width="100" fixed="left" />
        <el-table-column label="归属部门" prop="deptName" width="120" />
        <el-table-column label="归属客户" prop="customerName" width="140" />
        <el-table-column label="收款方供应商" prop="supplierName" width="140" />
        <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(bizDictionary.Currency)" />

        <el-table-column label="成衣检测费" prop="garmentTestingFee" width="120" align="right">
          <template #default="{ row }">{{ formatMoney(row.garmentTestingFee, row.currency) }}</template>
        </el-table-column>

        <el-table-column label="面料检测费" prop="fabricTestingFee" width="120" align="right">
          <template #default="{ row }">{{ formatMoney(row.fabricTestingFee, row.currency) }}</template>
        </el-table-column>

        <el-table-column label="辅料检测费" prop="accessoryTestingFee" width="120" align="right">
          <template #default="{ row }">{{ formatMoney(row.accessoryTestingFee, row.currency) }}</template>
        </el-table-column>

        <el-table-column label="合计" prop="total" width="120" align="right">
          <template #default="{ row }">{{ formatMoney(row.total, row.currency) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import DeptSelect from '@/application/view/domain/user/select/DeptSelect.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import purchaseTestingFeeReportApi from '@/application/api/purchaseTestingFeeReportApi';
import type { PurchaseTestingFeeReportItemDto } from '@/application/model/dto/PurchaseTestingFeeReportItemDto';
import type { SupplierSummaryItem } from '@/application/model/dto/PurchaseTestingFeeReportDto';
import type { PurchaseTestingFeeReportQuery } from '@/application/model/query/PurchaseTestingFeeReportQuery';
import utils from '@/framework/util/Utils';
import { Dictionary } from '@/framework/util/Dictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';

const queryParams = ref<PurchaseTestingFeeReportQuery>({
  paymentMonthStart: undefined,
  paymentMonthEnd: undefined,
  deptId: undefined,
  ownedCustomerId: undefined,
  supplierId: undefined,
  feeType: undefined,
});

const isLoading = ref(false);
const reportItems = ref<PurchaseTestingFeeReportItemDto[]>([]);
const summaryByCurrency = ref<Record<string, number>>({});
const supplierSummary = ref<SupplierSummaryItem[]>([]);

const feeTypeDict = Dictionary.fromObject({
  GARMENT_TESTING_FEE: { name: 'GARMENT_TESTING_FEE', label: '成衣检测费' },
  FABRIC_TESTING_FEE: { name: 'FABRIC_TESTING_FEE', label: '面料检测费' },
  ACCESSORY_TESTING_FEE: { name: 'ACCESSORY_TESTING_FEE', label: '辅料检测费' },
});

const query = async () => {
  isLoading.value = true;
  try {
    const result = await purchaseTestingFeeReportApi.query(queryParams.value);
    reportItems.value = result.items ?? [];
    summaryByCurrency.value = result.summaryByCurrency ?? {};
    supplierSummary.value = result.supplierSummary ?? [];
  } catch (error) {
    console.error(error);
  } finally {
    isLoading.value = false;
  }
};

const resetQuery = () => {
  queryParams.value = {
    paymentMonthStart: undefined,
    paymentMonthEnd: undefined,
    deptId: undefined,
    ownedCustomerId: undefined,
    supplierId: undefined,
    feeType: undefined,
  };
  query();
};

const formatMoney = (amount: number | undefined, currency: string | undefined): string => {
  if (!amount) return '-';
  return utils.formatter.money(amount, { currency: currency || 'CNY' });
};

onMounted(query);
</script>