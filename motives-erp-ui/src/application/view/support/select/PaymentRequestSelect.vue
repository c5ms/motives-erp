<template>
  <el-dialog v-model="visible" title="选择付款申请" width="800px" :close-on-click-modal="false">
    <el-table :data="paymentRequests" v-loading="loading" border height="350px" row-key="id" highlight-current-row @current-change="handleCurrentChange">
      <el-table-column label="付款申请编号" prop="no" min-width="130" />
      <el-table-column label="申请金额" prop="totalAmount" align="right" width="120" :formatter="appGridFormatter.moneyFromRow(r => r.currency)" />
      <el-table-column label="币种" prop="currency" align="center" width="80" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
      <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.PaymentRequestStatus)" />
      <el-table-column label="收款方" min-width="120">
        <template #default="{ row }">
          {{ row.payeeName }}
        </template>
      </el-table-column>
    </el-table>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :disabled="!selected" type="primary" @click="confirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import paymentRequestApi from '@/application/api/paymentRequestApi';
import type { PaymentRequestDto } from '@/application/model/dto/PaymentRequestDto';

const props = defineProps<{
  payeeId?: number;
  currency?: string;
}>();

const visible = defineModel<boolean>({ required: true });
const emits = defineEmits<{ change: [paymentRequest: PaymentRequestDto | null] }>();

const paymentRequests = ref<PaymentRequestDto[]>([]);
const selected = ref<PaymentRequestDto | null>(null);
const loading = ref(false);

const load = async () => {
  try {
    loading.value = true;
    const result = await paymentRequestApi.query({ 
      status: 'PENDING'
    }, { page: 0, size: 50 });
    paymentRequests.value = (result.items ?? []).filter(r => 
      (!props.payeeId || r.payeeId === props.payeeId) &&
      (!props.currency || r.currency === props.currency)
    );
  } finally {
    loading.value = false;
  }
};

const handleCurrentChange = (row: PaymentRequestDto | null) => {
  selected.value = row;
};

const confirm = () => {
  emits('change', selected.value);
  visible.value = false;
};

watch(visible, v => {
  if (v) {
    selected.value = null;
    load();
  }
});
</script>