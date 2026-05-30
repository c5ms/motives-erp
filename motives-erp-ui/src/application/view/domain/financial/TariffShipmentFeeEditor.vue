<template>
  <el-dialog v-model="visible" :close-on-click-modal="false" :title="dialogTitle" width="800px" @close="handleClose">
    <el-table :data="readonly ? fees : editableItems" :row-class-name="getRowClass" border empty-text="暂无扣补款" show-overflow-tooltip size="small">
      <el-table-column v-slot="{ row }" label="费用类型" min-width="140" prop="feeType">
        <template v-if="readonly">
          <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.feeType" />
        </template>
        <rich-cell-editor v-else v-model="row.item.feeType" :is-editing="true" type="select" :options="feeTypeOptions" @change="() => markChanged(row)">
          <template #display>
            <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.item.feeType" />
          </template>
        </rich-cell-editor>
      </el-table-column>
      <el-table-column v-slot="{ row }" align="right" label="金额" prop="amount" width="120">
        <template v-if="readonly">
          {{ utils.formatter.money(row.amount) }}
        </template>
        <rich-cell-editor v-else v-model="row.item.amount" :is-editing="true" :precision="2" type="number" @change="() => markChanged(row)">
          <template #display>
            {{ utils.formatter.money(row.item.amount) }}
          </template>
        </rich-cell-editor>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="备注" min-width="160" prop="remark">
        <template v-if="readonly">
          {{ row.remark || '-' }}
        </template>
        <rich-cell-editor v-else v-model="row.item.remark" :is-editing="true" type="text" @change="() => markChanged(row)" />
      </el-table-column>
      <el-table-column v-if="!readonly" v-slot="{ row, $index }" align="center" fixed="right" label="操作" width="100">
        <el-button-group>
          <el-button :icon="CopyDocument" size="small" type="primary" @click="copyOne($index, row.item)" />
          <el-button :icon="Delete" size="small" type="warning" @click="markDeleted(row)" />
        </el-button-group>
      </el-table-column>
    </el-table>

    <div class="flex justify-between items-center p-2 bg-gray-50 border border-t-0 border-gray-200 mt-2">
      <el-button v-if="!readonly" :icon="Plus" size="small" type="primary" @click="addNew">添加</el-button>
      <span class="text-red-600 font-bold">合计：{{ utils.formatter.money(readonly ? feeSummaryReadonly : feeSummary) }}</span>
    </div>

    <template #footer>
      <el-button @click="handleClose">{{ readonly ? '关闭' : '取消' }}</el-button>
      <el-button v-if="!readonly" :loading="saving" type="primary" @click="handleSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import { CopyDocument, Delete, Plus } from '@element-plus/icons-vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import utils from '@/framework/util/Utils';
import tariffSettlementApi from '@/application/api/tariffSettlementApi';
import Notifier from '@/framework/util/Notifier';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { TariffSettlementFeeDto } from '@/application/model/dto/TariffSettlementFeeDto';
import XEUtils from 'xe-utils/ctor';

const props = defineProps<{
  modelValue: boolean;
  shipment?: BulkShipmentDto | null;
  settlementId?: number;
  readonly?: boolean;
}>();

const emits = defineEmits<{
  (e: 'update:modelValue', value: boolean): void;
  (e: 'saved'): void;
}>();

const saving = ref(false);
const fees = computed(() => props.shipment?.tariffFees ?? []);

const { markChanged, markDeleted, startEditAll, addItem, insertItem, initial, editableItems } = useArrayEditor<TariffSettlementFeeDto>([]);

const visible = computed({
  get: () => props.modelValue,
  set: value => emits('update:modelValue', value),
});

const dialogTitle = computed(() => {
  const shipmentNo = props.shipment?.no || '出货单';
  return props.readonly ? `扣补款明细 - ${shipmentNo}` : `扣补款 - ${shipmentNo}`;
});

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const feeTypeOptions = computed(() => [{ label: '请选择', value: '' }, ...SysDictionary.FeeType.entries.map(e => ({ label: e.label, value: e.code }))]);

const feeSummary = computed(() => {
  return editableItems.filter((r: EditableItem<TariffSettlementFeeDto>) => !r.isDeleted).reduce((sum: number, r: EditableItem<TariffSettlementFeeDto>) => sum + roundMoney(r.item.amount ?? 0), 0);
});

const feeSummaryReadonly = computed(() => {
  return fees.value.reduce((sum, f) => sum + roundMoney(f.amount ?? 0), 0);
});

watch(
  () => props.shipment,
  shipment => {
    if (shipment && props.modelValue) {
      initial(shipment.tariffFees ?? []);
      if (!props.readonly) {
        startEditAll();
      }
    }
  },
  { immediate: true, deep: true },
);

watch(
  () => props.modelValue,
  val => {
    if (val && props.shipment) {
      initial(props.shipment.tariffFees ?? []);
      if (!props.readonly) {
        startEditAll();
      }
    }
  },
);

const getRowClass = ({ row }: { row: EditableItem<TariffSettlementFeeDto> | TariffSettlementFeeDto }) => {
  if (props.readonly) return '';
  if ('isDeleted' in row && row.isDeleted) return 'text-gray-300 line-through';
  return '';
};

const addNew = () => {
  addItem({ feeType: '', amount: 0, remark: '' });
};

const copyOne = (idx: number, from: TariffSettlementFeeDto) => {
  const cloned = XEUtils.clone(from, true) as TariffSettlementFeeDto;
  delete cloned.id;
  insertItem(idx + 1, cloned);
};

const handleClose = () => {
  visible.value = false;
};

const handleSave = async () => {
  if (!props.shipment?.id || !props.settlementId) return;

  for (let i = 0; i < editableItems.length; i++) {
    const row = editableItems[i];
    if (row.isDeleted) continue;
    if (!row.item.feeType?.trim()) {
      Notifier.messageWarning(`第 ${i + 1} 行：请选择费用类型`);
      return;
    }
  }

  const feesToSave = editableItems.filter((r: EditableItem<TariffSettlementFeeDto>) => !r.isDeleted).map((r: EditableItem<TariffSettlementFeeDto>) => r.item);

  try {
    saving.value = true;
    await tariffSettlementApi.updateShipmentFees(props.settlementId, props.shipment.id, feesToSave);
    Notifier.messageSuccess('扣补款已保存');
    visible.value = false;
    emits('saved');
  } finally {
    saving.value = false;
  }
};
</script>
