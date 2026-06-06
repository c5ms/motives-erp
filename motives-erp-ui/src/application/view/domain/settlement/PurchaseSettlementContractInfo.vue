<template>
  <app-panel :icon="Document" :is-loading="loading" title="合同信息">
    <el-descriptions v-if="contract" :column="4" border label-width="8em">
      <el-descriptions-item label="采购单">
        <router-link v-if="contract.id" :to="{ name: SystemPages.PurchaseOrderMgr, query: { id: contract.id } }" class="text-blue-600 hover:underline">
          {{ contract.no ?? '-' }}
        </router-link>
        <span v-else>{{ contract.no ?? '-' }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="供应商">{{ contract.supplier?.shortName }}</el-descriptions-item>
      <el-descriptions-item label="往来账户">{{ contract.company?.shortName ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="客户">{{ contract.customer?.shortName }}</el-descriptions-item>
      <el-descriptions-item label="物料类型">
        <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="contract.materialCategory" />
      </el-descriptions-item>
      <el-descriptions-item label="币种">{{ BizDictionary.Currency.findLabel(contract.currency ?? '') }}</el-descriptions-item>
      <el-descriptions-item label="含税总额">{{ utils.formatter.money(contract.totalAmountWithTax, { currency: contract.currency }) }}</el-descriptions-item>
      <el-descriptions-item label="签订日期">{{ contract.signingDate || '' }}</el-descriptions-item>
      <el-descriptions-item label="合同账期">{{ contract.paymentTerm }}</el-descriptions-item>
      <el-descriptions-item label="价格条款">{{ SysDictionary.Incoterms.findLabel(contract.incoterms) || '' }}</el-descriptions-item>
      <el-descriptions-item label="付款方式">{{ BizDictionary.PaymentMethod.findLabel(contract.paymentMethod) }}</el-descriptions-item>
      <el-descriptions-item label="税率">{{ contract.taxRate != null ? contract.taxRate + '%' : '' }}</el-descriptions-item>
    </el-descriptions>

    <!-- 合同附加费用说明 -->
    <div v-if="hasContractFees" class="mt-4 flex items-center">
      <span class="text-red-600 font-bold">合同附加费用：</span>
      <span class="text-red-500 font-bold ml-1">{{ contractFees.length }}项</span>
      <span class="text-red-500 font-bold ml-2">（合计：{{ utils.formatter.money(totalFeeAmount, { currency: contract?.currency }) }}）</span>
      <el-button size="small" type="danger" link class="ml-2" @click="showFeeDialog = true">
        <el-icon><View /></el-icon>
        <span class="ml-1">查看</span>
      </el-button>
    </div>

    <!-- 合同附加费用详情对话框 -->
    <el-dialog v-model="showFeeDialog" title="合同附加费用明细" width="600px">
      <el-table :data="contractFees" border size="small">
        <el-table-column label="费用类型" prop="feeType" width="120">
          <template #default="{ row }">
            <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.feeType" />
          </template>
        </el-table-column>
        <el-table-column label="金额" prop="amount" width="120" align="right">
          <template #default="{ row }">
            {{ utils.formatter.money(row.amount, { currency: contract?.currency }) }}
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" />
      </el-table>
      <div class="text-right mt-2">
        <span class="text-gray-600">合计：</span>
        <span class="font-bold">{{ utils.formatter.money(totalFeeAmount, { currency: contract?.currency }) }}</span>
      </div>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import { Document, View } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import { SystemPages } from '@/application/common/SystemPages';
import utils from '@/framework/util/Utils';
import purchaseOrderApi from '@/application/api/purchaseOrderApi';
import type { PurchaseSettlementDto } from '@/application/model/dto/PurchaseSettlementDto';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto';
import type { PurchaseOrderFeeDto } from '@/application/model/dto/PurchaseOrderFeeDto';

const props = defineProps<{
  settlement?: PurchaseSettlementDto | null;
}>();

const loading = ref(false);
const contract = ref<PurchaseOrderDto | null>(null);
const contractFees = ref<PurchaseOrderFeeDto[]>([]);
const showFeeDialog = ref(false);

const hasContractFees = computed(() => contractFees.value.length > 0);
const totalFeeAmount = computed(() => 
  contractFees.value.reduce((sum, f) => sum + (f.amount ?? 0), 0)
);

watch(
  () => [props.settlement?.purchaseOrderId, props.settlement?.version] as const,
  async ([purchaseOrderId]) => {
    if (purchaseOrderId == null) {
      contract.value = null;
      contractFees.value = [];
      return;
    }
    try {
      loading.value = true;
      contract.value = await purchaseOrderApi.getById(purchaseOrderId);
      contractFees.value = await purchaseOrderApi.listFees(purchaseOrderId);
    } catch {
      contract.value = null;
      contractFees.value = [];
    } finally {
      loading.value = false;
    }
  },
  { immediate: true },
);
</script>
