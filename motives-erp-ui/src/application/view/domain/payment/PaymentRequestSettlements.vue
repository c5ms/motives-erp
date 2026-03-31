<template>
  <app-panel :icon="List" title="关联结算单">
    <template v-if="canEdit" #buttons>
      <el-button :icon="Plus" type="primary" @click="handleAddSettlement">添加结算单</el-button>
    </template>

    <el-table :data="settlements" border height="300px" row-key="id" show-overflow-tooltip>
      <el-table-column fixed label="结算单编号" min-width="130">
        <template #default="{ row }">
          <material-purchase-settlement-link
            v-if="paymentRequest?.biz === 'PURCHASE'"
            :settlement-id="row.id"
            :settlement-no="row.no?.toString()"
          />
          <production-settlement-link
            v-else
            :settlement-id="row.id"
            :settlement-no="row.no?.toString()"
          />
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(settlementStatusDict)"/>
      <el-table-column label="合同编号" min-width="130">
        <template #default="{ row }">
          <purchase-contract-link
            v-if="paymentRequest?.biz === 'PURCHASE'"
            :contract-id="row.contractId"
            :contract-no="row.contract?.no?.toString()"
          />
          <production-contract-link
            v-else
            :contract-id="row.contractId"
            :contract-no="row.contract?.no?.toString()"
          />
        </template>
      </el-table-column>
      <el-table-column v-if="paymentRequest?.biz === 'PRODUCTION'" label="客户" min-width="100">
        <template #default="{ row }">
          {{ row.customer?.shortName ?? '-' }}
        </template>
      </el-table-column>
      <el-table-column label="结算日期" prop="settlementDate" align="center" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
      <el-table-column align="right" label="金额" min-width="120">
        <template #default="{ row }">
          <el-tooltip placement="top" :disabled="!hasAmountBreakdown(row)">
            <template #content>
              <div class="text-sm">
                <div>结算金额: {{ utils.formatter.money(row.totalSettledAmount, { currency: paymentRequest?.currency }) }}</div>
                <div>费用金额: {{ utils.formatter.money(row.totalContractFeeAmount, { currency: paymentRequest?.currency }) }}</div>
                <div class="border-t border-gray-400 mt-1 pt-1">总金额: {{ utils.formatter.money(row.totalAmount, { currency: paymentRequest?.currency }) }}</div>
              </div>
            </template>
            <span class="cursor-pointer">{{ utils.formatter.money(row.totalAmount, { currency: paymentRequest?.currency }) }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column v-if="canEdit" label="操作" align="center" width="80" fixed="right">
        <template #default="{ row }">
          <el-button :icon="Delete" link type="danger" @click="handleRemoveSettlement(row)"/>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>

  <MaterialPurchaseSettlementSelectWindowForPayment
    v-if="paymentRequest?.biz === 'PURCHASE'"
    v-model="showSelectWindow"
    :payment-request-id="paymentRequest!.id!"
    @change="handleSelectSettlement"
  />

  <ProductionSettlementSelectWindowForPayment
    v-if="paymentRequest?.biz === 'PRODUCTION'"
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
import { SystemFormats } from "@/application/common/const";
import paymentRequestApi from "@/application/api/paymentRequestApi";
import type { PaymentRequestDto } from "@/application/model/dto/PaymentRequestDto";
import type { MaterialPurchaseSettlementDto } from "@/application/model/dto/MaterialPurchaseSettlementDto";
import type { ProductionSettlementDto } from "@/application/model/dto/ProductionSettlementDto";
import Notifier from "@/framework/util/Notifier";
import utils from "@/framework/util/Utils";
import ProductionSettlementSelectWindowForPayment from "@/application/view/support/select/ProductionSettlementSelectWindowForPayment.vue";
import MaterialPurchaseSettlementSelectWindowForPayment from "@/application/view/support/select/MaterialPurchaseSettlementSelectWindowForPayment.vue";
import MaterialPurchaseSettlementLink from "@/application/view/support/link/MaterialPurchaseSettlementLink.vue";
import ProductionSettlementLink from "@/application/view/support/link/ProductionSettlementLink.vue";
import PurchaseContractLink from "@/application/view/support/link/MaterialPurchaseContractLink.vue";
import ProductionContractLink from "@/application/view/support/link/ProductionContractLink.vue";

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
  if (props.paymentRequest?.biz === "PURCHASE") {
    return SysDictionary.MaterialPurchaseSettlementStatus;
  }
  return SysDictionary.ProductionSettlementStatus;
});

const settlements = computed(() => {
  if (props.paymentRequest?.biz === "PURCHASE") {
    return props.paymentRequest.materialSettlements ?? [];
  }
  return props.paymentRequest.productionSettlements ?? [];
});

const hasAmountBreakdown = (row: MaterialPurchaseSettlementDto | ProductionSettlementDto) => {
  return row.totalSettledAmount != null || row.totalContractFeeAmount != null;
};

const handleAddSettlement = () => {
  showSelectWindow.value = true;
};

const handleSelectSettlement = async (settlement: MaterialPurchaseSettlementDto | ProductionSettlementDto | null) => {
  if (!settlement?.id) return;

  try {
    loading.value = true;
    if (props.paymentRequest?.biz === "PURCHASE") {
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
    if (props.paymentRequest?.biz === "PURCHASE") {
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
