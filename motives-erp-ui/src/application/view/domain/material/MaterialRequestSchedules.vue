<template>
  <app-panel :icon="List" :isLoading="panelLoading" title="已做计划">
    <template #buttons>
      <el-button :icon="Refresh" :loading="panelLoading" type="primary" @click="handleRefresh" />
    </template>

    <div class="space-y-4">
      <div>
        <div class="text-sm font-semibold text-gray-700 mb-2">采购计划</div>
        <el-table :data="schedules" border highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" align="center" width="60" />
          <el-table-column label="合同" width="160">
            <template #default="{ row }">
              <purchase-contract-cell v-if="row.contract" :contract="row.contract" />
              <template v-else>
                <span class="text-gray-400">未做合同</span>
                <el-button :icon="Document" link size="small" type="primary" @click="handleCreateContract(row)">做合同</el-button>
              </template>
            </template>
          </el-table-column>
          <el-table-column label="物料名称" prop="material.invoiceName" min-width="140">
            <template #default="{ row }">{{ row.material?.invoiceName || row.material?.name || '-' }}</template>
          </el-table-column>
          <el-table-column label="物料分类" width="100">
            <template #default="{ row }">
              <app-dict-render v-if="row.material?.category" :dictionary="SysDictionary.MaterialCategory" :value="row.material.category" plain />
            </template>
          </el-table-column>
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" />
          <el-table-column label="客户品号" prop="material.customerArticle" width="120" />
          <el-table-column label="颜色" prop="material.color" width="80" />
          <el-table-column label="规格" prop="material.specification" width="100" />
          <el-table-column label="成分" prop="material.composition" width="100" />
          <el-table-column label="供应商" width="120">
            <template #default="{ row }">{{ row.supplier?.shortName || row.supplier?.name || '-' }}</template>
          </el-table-column>
          <el-table-column label="采购数量" width="120" align="right">
            <template #default="{ row }">
              {{ utils.formatter.number(row.purchaseQuantity, { digits: 2 }) }}
              {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120" align="right">
            <template #default="{ row }">
              <span v-if="row.unitPrice">{{ formatMoney(row.unitPrice, row.currency) }}/{{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="120" align="right">
            <template #default="{ row }">
              <span v-if="row.purchaseAmount">{{ formatMoney(row.purchaseAmount, row.currency) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" show-overflow-tooltip width="120" />
        </el-table>
      </div>

      <div v-if="transfers.length > 0">
        <div class="text-sm font-semibold text-gray-700 mb-2">调拨计划</div>
        <el-table :data="transfers" border highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" align="center" width="60" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <span v-if="row.transferStatus === 'ORDER_DRAFT' || row.transferStatus === 'ORDER_EFFECTIVE'">已入调拨单</span>
              <span v-else class="text-gray-400">未做调拨</span>
            </template>
          </el-table-column>
          <el-table-column label="物料名称" min-width="140">
            <template #default="{ row }">{{ row.material?.invoiceName || row.material?.name || '-' }}</template>
          </el-table-column>
          <el-table-column label="物料分类" width="100">
            <template #default="{ row }">
              <app-dict-render v-if="row.material?.category" :dictionary="SysDictionary.MaterialCategory" :value="row.material.category" plain />
            </template>
          </el-table-column>
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" />
          <el-table-column label="客户品号" prop="material.customerArticle" width="120" />
          <el-table-column label="颜色" prop="material.color" width="80" />
          <el-table-column label="规格" prop="material.specification" width="100" />
          <el-table-column label="成分" prop="material.composition" width="100" />
          <el-table-column label="调出位置" width="100">
            <template #default="{ row }">{{ row.originalFactory?.shortName || row.originalFactory?.name || '-' }}</template>
          </el-table-column>
          <el-table-column label="收料位置" width="100">
            <template #default="{ row }">{{ row.receiveFactory?.shortName || row.receiveFactory?.name || '-' }}</template>
          </el-table-column>
          <el-table-column label="交期" prop="deliveryDate" width="110" />
          <el-table-column label="调拨数量" width="120" align="right">
            <template #default="{ row }">
              {{ utils.formatter.number(row.transferQty, { digits: 2 }) }}
              {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}
            </template>
          </el-table-column>
          <el-table-column label="到料数量" width="120" align="right">
            <template #default="{ row }">
              <span v-if="row.receivedQty && row.material?.conversionRate">
                {{ utils.formatter.number(getTransferReceivedInPurchaseUnit(row), { digits: 2 }) }}
                {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="到料进度" width="120">
            <template #default="{ row }">
              <progress-line :total="row.transferQty || 0" :value="getTransferReceivedInPurchaseUnit(row)" warning-if-overflow />
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120" align="right">
            <template #default="{ row }">
              <span v-if="row.unitPrice">{{ formatMoney(row.unitPrice, row.currency) }}/{{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" show-overflow-tooltip width="100" />
        </el-table>
      </div>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { Document, List, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import materialPurchaseScheduleApi from '@/application/api/materialPurchaseScheduleApi.ts';
import type { MaterialPurchaseScheduleDto } from '@/application/model/dto/MaterialPurchaseScheduleDto';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import { computed, onMounted, ref, watch } from 'vue';
import Notifier from '@/framework/util/Notifier.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import PurchaseContractCell from '@/application/view/support/cell/MaterialPurchaseContractCell.vue';
import ProgressLine from '@/application/view/common/ProgressLine.vue';
import materialTransferScheduleApi from '@/application/api/materialTransferScheduleApi.ts';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import { useRouter } from 'vue-router';
import { putQuickActions } from '@/framework/util/QuickActions.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import { SystemPages } from '@/application/common/SystemPages';

const props = defineProps<{
  request: MaterialRequestDto;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const router = useRouter();

const schedules = ref<MaterialPurchaseScheduleDto[]>([]);
const isLoading = ref(false);
const transfers = ref<MaterialTransferScheduleDto[]>([]);
const isTransferLoading = ref(false);
const panelLoading = computed(() => isLoading.value || isTransferLoading.value);

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, { currency: currency || 'CNY' });
};

const getTransferReceivedInPurchaseUnit = (row: MaterialTransferScheduleDto) => {
  if (!row.receivedQty || !row.material?.conversionRate || row.material.conversionRate <= 0) {
    return 0;
  }
  return row.receivedQty / row.material.conversionRate;
};

const querySchedules = async () => {
  try {
    isLoading.value = true;
    schedules.value = await materialPurchaseScheduleApi.listByPlanId(props.request.id!);
  } finally {
    isLoading.value = false;
  }
};

const queryTransfers = async () => {
  if (!props.request.id) {
    transfers.value = [];
    return;
  }
  try {
    isTransferLoading.value = true;
    transfers.value = await materialTransferScheduleApi.listByPlanId(props.request.id);
  } finally {
    isTransferLoading.value = false;
  }
};

const handleRefresh = async () => {
  await querySchedules();
  await queryTransfers();
};

const handleCreateContract = (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  putQuickActions(SystemConsts.quick_action_create_purchase_contract, {
    supplierId: purchaseSchedule.supplierId ?? purchaseSchedule.supplier?.id,
    customerId: purchaseSchedule.customer?.id,
    currency: purchaseSchedule.currency,
    purpose: purchaseSchedule.purpose,
    materialCategory: purchaseSchedule.material?.category,
    isCustomerSpecified: purchaseSchedule.isCustomerSpecified,
    scheduleId: purchaseSchedule.id,
  });
  router.push({ name: SystemPages.purchase_contract_mgr });
};

onMounted(async () => {
  await querySchedules();
  await queryTransfers();
});

watch(
  () => props.request.version,
  async () => {
    await querySchedules();
    await queryTransfers();
  },
);
</script>
