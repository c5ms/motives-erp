<template>
  <el-dialog v-model="visible" append-to-body title="费用分摊" width="80%" @close="handleClose">
    <div class="p-2">
      <div class="mb-4 flex items-center gap-4 p-3 bg-gray-50 rounded">
        <span class="font-semibold">费用编号: {{ otherFee?.no || '-' }}</span>
        <span>费用类型: <app-dict-render :dictionary="SysDictionary.FeeType" :value="otherFee?.feeType" /></span>
        <span v-if="unallocatedAmount > 0">
          待分摊金额: <span class="text-red-600 font-bold">{{ utils.formatter.money(unallocatedAmount, { currency: otherFee?.currency }) }}</span>
        </span>
        <span v-else>
          已分摊金额: <span class="text-green-600 font-bold">{{ utils.formatter.money(allocatedAmount, { currency: otherFee?.currency }) }}</span>
        </span>
      </div>

      <el-table :data="batches" border size="small" show-overflow-tooltip>
        <el-table-column label="批次号" min-width="150">
          <template #default="{ row }">
            <div class="text-xs leading-relaxed">
              <div class="font-semibold">{{ row.material?.invoiceName || '-' }}</div>
              <div class="text-gray-500">{{ row.materialReceiptNo || '-' }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="结算数量" prop="settledQty" width="100" align="right" />
        <el-table-column label="结算金额" width="120" align="right">
          <template #default="{ row }">
            {{ utils.formatter.money(row.settledAmount, { currency: currency }) }}
          </template>
        </el-table-column>
        <el-table-column label="分摊金额" width="150" align="right">
          <template #default="{ row }">
            <el-input-number v-model="row.allocateAmount" :controls="false" :min="0" :precision="2" size="small" style="width: 120px" />
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-between items-center p-2 bg-gray-50 border border-gray-200 rounded">
        <span>已分摊金额: <span class="font-bold">{{ utils.formatter.money(totalAllocated, { currency: otherFee?.currency }) }}</span></span>
        <span :class="isExactAllocated ? 'text-green-600' : 'text-red-600'" class="font-bold">
          {{ isExactAllocated ? '已完全分摊' : formatDifference() }}
        </span>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button :disabled="!isExactAllocated" :loading="saving" type="primary" @click="handleSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import utils from '@/framework/util/Utils';
import purchaseSettlementApi from '@/application/api/purchaseSettlementApi';
import Notifier from '@/framework/util/Notifier';
import type { OtherFeeDto } from '@/application/model/dto/OtherFeeDto';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';

interface BatchWithAllocate extends MaterialBatchDto {
  allocateAmount?: number;
}

const emits = defineEmits<{ allocated: [] }>();
const visible = defineModel<boolean>();
const props = defineProps<{
  settlementId: number;
  otherFee: OtherFeeDto | null;
}>();

const batches = ref<BatchWithAllocate[]>([]);
const saving = ref(false);
const loading = ref(false);

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const currency = computed(() => props.otherFee?.currency ?? '');
const totalAmount = computed(() => props.otherFee?.amount ?? 0);
const allocatedAmount = computed(() => props.otherFee?.allocatedAmount ?? 0);
const unallocatedAmount = computed(() => totalAmount.value - allocatedAmount.value);
const totalAllocated = computed(() => batches.value.reduce((sum: number, b) => sum + roundMoney(b.allocateAmount ?? 0), 0));
const isExactAllocated = computed(() => totalAllocated.value === totalAmount.value);
const formatDifference = () => {
  const diff = totalAmount.value - totalAllocated.value;
  const absDiff = Math.abs(diff);
  const diffText = utils.formatter.money(absDiff, { currency: props.otherFee?.currency });
  return diff > 0 ? `差额: ${diffText} (待分摊)` : `差额: ${diffText} (超额)`;
};

const loadBatches = async () => {
  if (!visible.value || !props.settlementId) return;
  try {
    loading.value = true;
    const data = await purchaseSettlementApi.listBoundBatches(props.settlementId);
    batches.value = data.map(b => {
      const existingAllocation = b.allocations?.find(a => a.otherFeeId === props.otherFee?.id);
      return { ...b, allocateAmount: existingAllocation?.amount ?? 0 };
    });
  } finally {
    loading.value = false;
  }
};

watch(visible, newVal => {
  if (newVal) loadBatches();
});

const handleSave = async () => {
  if (!isExactAllocated.value) {
    const diff = totalAmount.value - totalAllocated.value;
    if (diff > 0) {
      Notifier.messageWarning(`还有 ${utils.formatter.money(diff, { currency: props.otherFee?.currency })} 待分摊`);
    } else {
      Notifier.messageWarning(`分摊金额超出 ${utils.formatter.money(Math.abs(diff), { currency: props.otherFee?.currency })}`);
    }
    return;
  }

  try {
    saving.value = true;
    const items = batches.value.filter((b: BatchWithAllocate) => (b.allocateAmount ?? 0) > 0).map((b: BatchWithAllocate) => ({
      materialBatchId: b.id!,
      amount: b.allocateAmount ?? 0,
    }));
    await purchaseSettlementApi.allocateOtherFee(props.settlementId, props.otherFee!.id!, items);
    Notifier.messageSuccess('费用分摊成功');
    emits('allocated');
    visible.value = false;
  } finally {
    saving.value = false;
  }
};

const handleClose = () => {
  visible.value = false;
};
</script>