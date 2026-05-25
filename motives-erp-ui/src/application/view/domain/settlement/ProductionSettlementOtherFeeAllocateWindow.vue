<template>
  <el-dialog v-model="visible" append-to-body title="费用分摊" width="80%" @close="handleClose">
    <div class="p-2">
      <div class="mb-4 flex items-center gap-4 p-3 bg-gray-50 rounded">
        <span class="font-semibold">费用编号: {{ otherFee?.no || '-' }}</span>
        <span>费用类型: <app-dict-render :dictionary="SysDictionary.FeeType" :value="otherFee?.feeType" /></span>
        <span v-if="unallocatedAmount > 0">
          待分摊金额: <span class="text-red-600 font-bold">{{ utils.formatter.money(unallocatedAmount) }}</span>
        </span>
        <span v-else>
          已分摊金额: <span class="text-green-600 font-bold">{{ utils.formatter.money(allocatedAmount) }}</span>
        </span>
      </div>

      <el-table :data="shipments" border size="small" show-overflow-tooltip>
        <el-table-column label="出货单号" min-width="130">
          <template #default="{ row }">
            <div class="text-xs leading-relaxed">
              <div class="font-semibold">{{ row.no || '-' }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="结算金额" width="120" align="right">
          <template #default="{ row }">
            {{ utils.formatter.money(row.settledAmount) }}
          </template>
        </el-table-column>
        <el-table-column label="分摊金额" width="150" align="right">
          <template #default="{ row }">
            <el-input-number v-model="row.allocateAmount" :controls="false" :min="0" :precision="2" size="small" style="width: 120px" />
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-between items-center p-2 bg-gray-50 border border-gray-200 rounded">
        <span>已分摊金额: <span class="font-bold">{{ utils.formatter.money(totalAllocated) }}</span></span>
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
import productionSettlementApi from '@/application/api/productionSettlementApi';
import Notifier from '@/framework/util/Notifier';
import type { OtherFeeDto } from '@/application/model/dto/OtherFeeDto';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto';

interface ShipmentWithAllocate extends BulkCostDto {
  allocateAmount?: number;
}

const emits = defineEmits<{ allocated: [] }>();
const visible = defineModel<boolean>();
const props = defineProps<{
  settlementId: number;
  otherFee: OtherFeeDto | null;
}>();

const shipments = ref<ShipmentWithAllocate[]>([]);
const saving = ref(false);
const loading = ref(false);

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const totalAmount = computed(() => props.otherFee?.amount ?? 0);
const allocatedAmount = computed(() => props.otherFee?.allocatedAmount ?? 0);
const unallocatedAmount = computed(() => totalAmount.value - allocatedAmount.value);
const totalAllocated = computed(() => shipments.value.reduce((sum, b) => sum + roundMoney(b.allocateAmount ?? 0), 0));
const isExactAllocated = computed(() => totalAllocated.value === totalAmount.value);
const formatDifference = () => {
  const diff = totalAmount.value - totalAllocated.value;
  const absDiff = Math.abs(diff);
  const diffText = utils.formatter.money(absDiff);
  return diff > 0 ? `差额: ${diffText} (待分摊)` : `差额: ${diffText} (超额)`;
};

const loadShipments = async () => {
  if (!visible.value || !props.settlementId) return;
  try {
    loading.value = true;
    const data = await productionSettlementApi.listBoundShipments(props.settlementId);
    shipments.value = data.map(s => {
      const existingAllocation = s.allocations?.find(a => a.otherFeeId === props.otherFee?.id);
      return { ...s, allocateAmount: existingAllocation?.amount ?? 0 };
    });
  } finally {
    loading.value = false;
  }
};

watch(visible, newVal => {
  if (newVal) loadShipments();
});

const handleSave = async () => {
  if (!isExactAllocated.value) {
    const diff = totalAmount.value - totalAllocated.value;
    if (diff > 0) {
      Notifier.messageWarning(`还有 ${utils.formatter.money(diff)} 待分摊`);
    } else {
      Notifier.messageWarning(`分摊金额超出 ${utils.formatter.money(Math.abs(diff))}`);
    }
    return;
  }
  try {
    saving.value = true;
    const allocations = shipments.value.filter(s => (s.allocateAmount ?? 0) > 0).map(s => ({
      shipmentId: s.id!,
      amount: s.allocateAmount ?? 0,
    }));
    await productionSettlementApi.allocateOtherFee(props.settlementId, props.otherFee!.id!, allocations);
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