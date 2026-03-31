<template>
  <app-panel :icon="List" title="关联结算单">
    <template v-if="canEdit" #buttons>
      <el-button :icon="Plus" type="primary" @click="handleAddSettlement">添加结算单</el-button>
    </template>

    <el-table :data="settlements" border height="300px" row-key="id" show-overflow-tooltip>
      <el-table-column fixed label="结算单编号" min-width="130" prop="no"/>
      <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(settlementStatusDict)"/>
      <el-table-column align="right" label="总金额" min-width="120" prop="totalAmount" :formatter="appGridFormatter.moneyFromRow(() => paymentRequest?.currency)"/>
      <el-table-column v-if="canEdit" label="操作" align="center" width="80" fixed="right">
        <template #default="{ row }">
          <el-button :icon="Delete" link type="danger" @click="handleRemoveSettlement(row)"/>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>

  <MaterialPurchaseSettlementSelectWindowForPayment
    v-if="paymentRequest?.biz === 'PURCHASE_SETTLEMENT'"
    v-model="showSelectWindow"
    :payment-request-id="paymentRequest!.id!"
    @change="handleSelectSettlement"
  />

  <ProductionSettlementSelectWindowForPayment
    v-if="paymentRequest?.biz === 'PRODUCTION_SETTLEMENT'"
    v-model="showSelectWindow"
    :payment-request-id="paymentRequest!.id!"
    @change="handleSelectSettlement"
  />
</template>

<script lang="ts" setup>
import { computed, ref } from "vue";
import { List, Plus, Delete } from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import SysDictionary from "@/application/dictionary/SysDictionary";
import paymentRequestApi from "@/application/api/paymentRequestApi";
import type { PaymentRequestDto } from "@/application/model/dto/PaymentRequestDto";
import type { MaterialPurchaseSettlementDto } from "@/application/model/dto/MaterialPurchaseSettlementDto";
import type { ProductionSettlementDto } from "@/application/model/dto/ProductionSettlementDto";
import Notifier from "@/framework/util/Notifier";

const props = defineProps<{
  paymentRequest: PaymentRequestDto;
  canEdit: boolean;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const showSelectWindow = ref(false);
const loading = ref(false);

const settlementStatusDict = computed(() => {
  if (props.paymentRequest?.biz === "PURCHASE_SETTLEMENT") {
    return SysDictionary.MaterialPurchaseSettlementStatus;
  }
  return SysDictionary.ProductionSettlementStatus;
});

const settlements = computed(() => {
  if (props.paymentRequest?.biz === "PURCHASE_SETTLEMENT") {
    return props.paymentRequest.materialSettlements ?? [];
  }
  return props.paymentRequest.productionSettlements ?? [];
});

const handleAddSettlement = () => {
  showSelectWindow.value = true;
};

const handleSelectSettlement = async (settlement: MaterialPurchaseSettlementDto | ProductionSettlementDto | null) => {
  if (!settlement?.id) return;

  try {
    loading.value = true;
    if (props.paymentRequest?.biz === "PURCHASE_SETTLEMENT") {
      await paymentRequestApi.addMaterialSettlement(props.paymentRequest.id!, settlement.id);
    } else {
      await paymentRequestApi.addProductionSettlement(props.paymentRequest.id!, settlement.id);
    }
    emits("changed");
  } catch (e) {
    Notifier.showError(e as Error);
  } finally {
    loading.value = false;
  }
};

const handleRemoveSettlement = async (settlement: MaterialPurchaseSettlementDto | ProductionSettlementDto) => {
  await Notifier.messageConfirm("确定移除该结算单吗？");
  try {
    loading.value = true;
    if (props.paymentRequest?.biz === "PURCHASE_SETTLEMENT") {
      await paymentRequestApi.removeMaterialSettlement(props.paymentRequest.id!, settlement.id!);
    } else {
      await paymentRequestApi.removeProductionSettlement(props.paymentRequest.id!, settlement.id!);
    }
    emits("changed");
  } catch (e) {
    Notifier.showError(e as Error);
  } finally {
    loading.value = false;
  }
};
</script>