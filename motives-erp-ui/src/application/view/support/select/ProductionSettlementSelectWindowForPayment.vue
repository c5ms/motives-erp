<template>
  <el-dialog v-model="visible" title="选择加工费结算单" width="1100px" :close-on-click-modal="false">
    <el-table ref="tableRef" :data="settlements" v-loading="loading" border height="400px" row-key="id" @selection-change="handleSelectionChange" @row-click="handleRowClick">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="结算单编号" prop="no" min-width="130" />
      <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.ProductionSettlementStatus)" />
      <el-table-column label="结算日期" prop="settlementDate" align="center" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
      <el-table-column label="结算人" prop="settler" align="center" width="80" />
      <el-table-column label="付款工厂" prop="paymentFactory.shortName" min-width="120" />
      <el-table-column label="币种" prop="productionContract.paymentCurrency" align="center" width="72" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
      <el-table-column label="合同编号" prop="productionContract.no" min-width="120" />
      <el-table-column align="right" label="合同金额" min-width="120" prop="productionContract.totalAmount" :formatter="appGridFormatter.moneyFromRow(r => r.productionContract?.paymentCurrency)" />
      <el-table-column align="right" label="结算金额" min-width="120" prop="totalAmount" :formatter="appGridFormatter.moneyFromRow(r => r.productionContract?.paymentCurrency)" />
    </el-table>

    <template #footer>
      <span class="text-gray-600">已选 {{ selected.length }} 条</span>
      <el-button @click="visible = false">取消</el-button>
      <el-button :disabled="selected.length === 0" type="primary" @click="confirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import type { TableInstance } from 'element-plus';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import { SystemConsts } from '@/application/common/SystemConsts';
import paymentRequestApi from '@/application/api/paymentRequestApi';
import type { ProductionSettlementDto } from '@/application/model/dto/ProductionSettlementDto';

const props = defineProps<{
  paymentRequestId: number;
}>();

const visible = defineModel<boolean>({ required: true });
const emits = defineEmits<{ change: [settlements: ProductionSettlementDto[]] }>();

const settlements = ref<ProductionSettlementDto[]>([]);
const selected = ref<ProductionSettlementDto[]>([]);
const tableRef = ref<TableInstance>();
const loading = ref(false);

const load = async () => {
  try {
    loading.value = true;
    settlements.value = await paymentRequestApi.listAvailableProductionSettlements(props.paymentRequestId);
  } finally {
    loading.value = false;
  }
};

const handleSelectionChange = (selection: ProductionSettlementDto[]) => {
  selected.value = selection;
};

const handleRowClick = (row: ProductionSettlementDto) => {
  tableRef.value?.toggleRowSelection(row);
};

const confirm = () => {
  emits('change', selected.value);
  visible.value = false;
};

watch(visible, v => {
  if (v) {
    selected.value = [];
    load();
  }
});
</script>
