<template>
  <app-panel :icon="Document" title="关联费用列表">
    <template #buttons>
      <el-button v-if="canEdit" :icon="Plus" size="small" type="primary" @click="showSelectWindow = true">关联登记费用</el-button>
    </template>

    <el-table v-if="otherFees.length > 0" :data="otherFees" border empty-text="暂无关联费用" show-overflow-tooltip size="small">
      <el-table-column label="费用编号" min-width="120">
        <template #default="{ row }">
          <span class="font-semibold">{{ row.no || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="费用类型" min-width="100">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.feeType" text />
        </template>
      </el-table-column>
      <el-table-column label="金额" min-width="100" align="right">
        <template #default="{ row }">
          <span class="font-semibold">{{ utils.formatter.money(row.amount) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="付款状态" min-width="80" align="center">
        <template #default="{ row }">
          <app-tag v-if="row.isPaid" type="success" text>已付款</app-tag>
          <app-tag v-else type="warning" text>未付款</app-tag>
        </template>
      </el-table-column>
      <el-table-column label="分摊状态" min-width="80" align="center">
        <template #default="{ row }">
          <app-tag v-if="row.allocationStatus === 'ALLOCATED'" type="success" text>已分摊</app-tag>
          <app-tag v-else type="warning" text>未分摊</app-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="160">
        <template #default="{ row }">
          <span>{{ row.remark || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canEdit" :icon="Share" link size="small" type="primary" @click="handleAllocate(row)">分摊</el-button>
          <el-button v-if="canEdit" :icon="Delete" link size="small" type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div v-else class="text-gray-400 text-center py-4">暂无关联费用</div>

    <div v-if="otherFees.length > 0" class="flex justify-end items-center p-2 bg-gray-50 border border-t-0 border-gray-200">
      <span class="text-red-600 font-bold">合计：{{ utils.formatter.money(totalOtherFeeAmount) }}</span>
      <span v-if="paidOffsetAmount > 0" class="ml-4 text-orange-600 font-bold">已付款扣除：{{ utils.formatter.money(paidOffsetAmount) }}</span>
    </div>

    <ProductionSettlementOtherFeeSelectWindow v-model="showSelectWindow" :settlement-id="settlementId" @selected="handleInclude" />
    <ProductionSettlementOtherFeeAllocateWindow v-model="showAllocateWindow" :settlement-id="settlementId" :other-fee="selectedOtherFee" @allocated="handleAllocated" />
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import { Delete, Document, Plus, Share } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppTag from '@/framework/component/AppTag.vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import utils from '@/framework/util/Utils';
import productionSettlementApi from '@/application/api/productionSettlementApi';
import Notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import type { ProductionSettlementDto } from '@/application/model/dto/ProductionSettlementDto';
import type { OtherFeeDto } from '@/application/model/dto/OtherFeeDto';
import ProductionSettlementOtherFeeSelectWindow from './ProductionSettlementOtherFeeSelectWindow.vue';
import ProductionSettlementOtherFeeAllocateWindow from './ProductionSettlementOtherFeeAllocateWindow.vue';

interface OtherFeeWithAllocated extends OtherFeeDto {
  allocatedAmount?: number;
}

const props = defineProps<{
  settlement: ProductionSettlementDto;
  canEdit: boolean;
}>();

const emits = defineEmits<{ (e: 'changed'): void }>();

const loading = useLoading();
const showSelectWindow = ref(false);
const showAllocateWindow = ref(false);
const selectedOtherFee = ref<OtherFeeDto | null>(null);
const otherFees = ref<OtherFeeWithAllocated[]>([]);

const settlementId = computed(() => props.settlement?.id ?? 0);
const totalOtherFeeAmount = computed(() => props.settlement?.totalOtherFeeAmount ?? 0);
const paidOffsetAmount = computed(() => props.settlement?.paidOtherFeeOffsetAmount ?? 0);

const loadOtherFees = () => {
  otherFees.value = (props.settlement?.otherFees ?? []).map(f => ({
    ...f,
    allocatedAmount: f.allocatedAmount ?? 0,
  }));
};

watch(
  () => props.settlement?.version,
  () => loadOtherFees(),
  { immediate: true },
);

const handleInclude = async (fee: OtherFeeDto) => {
  if (!fee?.id) return;
  try {
    loading.startLoading();
    await productionSettlementApi.includeOtherFee(settlementId.value, fee.id);
    Notifier.messageSuccess('费用已关联');
    emits('changed');
  } finally {
    loading.finishLoading();
  }
};

const handleRemove = async (fee: OtherFeeDto) => {
  if (!fee?.id) return;
  await Notifier.messageConfirm('确认移除该关联费用吗？');
  try {
    loading.startLoading();
    await productionSettlementApi.removeOtherFee(settlementId.value, fee.id);
    Notifier.messageSuccess('费用已移除');
    emits('changed');
  } finally {
    loading.finishLoading();
  }
};

const handleAllocate = (fee: OtherFeeDto) => {
  selectedOtherFee.value = fee;
  showAllocateWindow.value = true;
};

const handleAllocated = () => {
  emits('changed');
};
</script>
