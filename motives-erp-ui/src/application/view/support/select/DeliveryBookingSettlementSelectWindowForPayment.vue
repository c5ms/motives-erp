<template>
  <el-dialog v-model="visible" title="选择船务费结算单" width="1100px" :close-on-click-modal="false">
    <el-table
      :data="settlements"
      v-loading="loading"
      border
      height="400px"
      row-key="id"
      highlight-current-row
      @current-change="handleCurrentChange"
    >
      <el-table-column label="结算单编号" prop="no" min-width="130"/>
      <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.DeliveryBookingSettlementStatus)"/>
      <el-table-column label="结算日期" prop="settlementDate" align="center" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
      <el-table-column label="结算人" prop="settler" align="center" width="80"/>
      <el-table-column label="订舱单号" prop="deliveryBooking.no" min-width="120"/>
      <el-table-column label="付款方" prop="payer.name" min-width="120"/>
      <el-table-column label="收款方" prop="payee.shortName" min-width="100"/>
      <el-table-column label="币种" prop="currency" align="center" width="72" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
      <el-table-column align="right" label="结算金额" min-width="120" prop="totalAmount" :formatter="appGridFormatter.moneyFromRow(r => r.currency)"/>
    </el-table>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :disabled="!selected" type="primary" @click="confirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import SysDictionary from "@/application/dictionary/SysDictionary";
import BizDictionary from "@/application/dictionary/BizDictionary";
import { SystemConsts } from "@/application/common/SystemConsts";
import paymentRequestApi from "@/application/api/paymentRequestApi";
import type { DeliveryBookingSettlementDto } from "@/application/model/dto/DeliveryBookingSettlementDto";

const props = defineProps<{
  paymentRequestId: number;
}>();

const visible = defineModel<boolean>({ required: true });
const emits = defineEmits<{ change: [settlement: DeliveryBookingSettlementDto | null] }>();

const settlements = ref<DeliveryBookingSettlementDto[]>([]);
const selected = ref<DeliveryBookingSettlementDto | null>(null);
const loading = ref(false);

const load = async () => {
  try {
    loading.value = true;
    settlements.value = await paymentRequestApi.listAvailableDeliveryBookingSettlements(props.paymentRequestId);
  } finally {
    loading.value = false;
  }
};

const handleCurrentChange = (row: DeliveryBookingSettlementDto | null) => {
  selected.value = row;
};

const confirm = () => {
  emits("change", selected.value);
  visible.value = false;
};

watch(visible, (v) => {
  if (v) {
    selected.value = null;
    load();
  }
});
</script>