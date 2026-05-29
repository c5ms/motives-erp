<template>
  <app-panel :icon="Document" :is-loading="loading" title="合同信息">
    <el-descriptions v-if="contract" :column="4" border label-width="8em">
      <el-descriptions-item label="加工合同">
        <router-link v-if="contract.id" :to="{ name: SystemPages.production_contract_mgr, query: { id: contract.id } }" class="text-blue-600 hover:underline">
          {{ contract.no ?? '-' }}
        </router-link>
        <span v-else>{{ contract.no ?? '-' }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="生产工厂">{{ contract.productionFactory?.shortName }}</el-descriptions-item>
      <el-descriptions-item label="往来账户">{{ contract.company?.shortName ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="客户">{{ contract.customer?.shortName }}</el-descriptions-item>
      <el-descriptions-item label="付款工厂">{{ contract.paymentFactory?.shortName }}</el-descriptions-item>
      <el-descriptions-item label="币种">{{ contract.paymentCurrency ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="含税总额">{{ utils.formatter.money(contract.totalAmountWithTax, { currency: contract.paymentCurrency }) }}</el-descriptions-item>
      <el-descriptions-item label="签订日期">{{ contract.signingDate || '-' }}</el-descriptions-item>
      <el-descriptions-item label="合同账期">{{ contract.paymentTerm }}</el-descriptions-item>
      <el-descriptions-item label="付款方式">{{ BizDictionary.PaymentMethod.findLabel(contract.paymentMethod) }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="contract.status" />
      </el-descriptions-item>
      <el-descriptions-item label="税率">{{ contract.taxRate != null ? contract.taxRate + '%' : '-' }}</el-descriptions-item>
      <el-descriptions-item label="总数量">{{ contract.totalQuantity ?? '-' }}</el-descriptions-item>
    </el-descriptions>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Document } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import { SystemPages } from '@/application/common/SystemPages';
import utils from '@/framework/util/Utils';
import productionContractApi from '@/application/api/productionContractApi';
import type { ProductionSettlementDto } from '@/application/model/dto/ProductionSettlementDto';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';

const props = defineProps<{
  settlement?: ProductionSettlementDto | null;
}>();

const loading = ref(false);
const contract = ref<ProductionContractDto | null>(null);

watch(
  () => [props.settlement?.productionContractId, props.settlement?.version] as const,
  async ([contractId]) => {
    if (contractId == null) {
      contract.value = null;
      return;
    }
    try {
      loading.value = true;
      contract.value = await productionContractApi.getById(contractId);
    } catch {
      contract.value = null;
    } finally {
      loading.value = false;
    }
  },
  { immediate: true },
);
</script>
