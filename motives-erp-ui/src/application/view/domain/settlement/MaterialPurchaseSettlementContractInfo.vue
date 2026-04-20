<template>
  <app-panel :icon="Document" :is-loading="loading" title="合同信息">
    <el-descriptions v-if="contract" :column="4" border label-width="8em">
      <el-descriptions-item label="采购合同">
        <router-link
          v-if="contract.id"
          :to="{ name: SystemPages.purchase_contract_mgr, query: { id: contract.id } }"
          class="text-blue-600 hover:underline"
        >
          {{ contract.no ?? '-' }}
        </router-link>
        <span v-else>{{ contract.no ?? '-' }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="供应商">{{ contract.supplier?.shortName ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="客户">{{ contract.customer?.shortName ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="物料类型">
        <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="contract.materialCategory" text/>
      </el-descriptions-item>
      <el-descriptions-item label="币种">{{ BizDictionary.Currency.findLabel(contract.currency ?? '') }}</el-descriptions-item>
      <el-descriptions-item label="含税总额">{{ utils.formatter.money(contract.totalAmountWithTax, { currency: contract.currency }) }}</el-descriptions-item>
      <el-descriptions-item label="签订日期">{{ contract.signingDate || '' }}</el-descriptions-item>
      <el-descriptions-item label="合同账期">{{ contract.paymentTerm || '' }}</el-descriptions-item>
      <el-descriptions-item label="价格条款">{{ BizDictionary.Incoterms.findLabel(contract.incoterms) || '' }}</el-descriptions-item>
      <el-descriptions-item label="付款方式">{{ BizDictionary.PaymentMethod.findLabel(contract.paymentMethod) || '' }}</el-descriptions-item>
      <el-descriptions-item label="结算状态">{{ SysDictionary.SettlementStatus.findLabel(contract.settlementStatus ?? '') || '' }}</el-descriptions-item>
      <el-descriptions-item label="税率">{{ contract.taxRate != null ? contract.taxRate + '%' : '' }}</el-descriptions-item>
    </el-descriptions>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue";
import { Document } from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/dictionary/SysDictionary";
import BizDictionary from "@/application/dictionary/BizDictionary";
import { SystemPages } from "@/application/common/SystemPages";
import utils from "@/framework/util/Utils";
import materialPurchaseContractApi from "@/application/api/materialPurchaseContractApi";
import type { MaterialPurchaseSettlementDto } from "@/application/model/dto/MaterialPurchaseSettlementDto";
import type { MaterialPurchaseContractDto } from "@/application/model/dto/MaterialPurchaseContractDto";

const props = defineProps<{
  settlement?: MaterialPurchaseSettlementDto | null;
}>();

const loading = ref(false);
const contract = ref<MaterialPurchaseContractDto | null>(null);

watch(
  () => [props.settlement?.contractId, props.settlement?.version] as const,
  async ([contractId]) => {
    if (contractId == null) {
      contract.value = null;
      return;
    }
    try {
      loading.value = true;
      contract.value = await materialPurchaseContractApi.getById(contractId);
    } catch {
      contract.value = null;
    } finally {
      loading.value = false;
    }
  },
  { immediate: true }
);
</script>
