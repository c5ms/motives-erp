<template>
  <app-panel :icon="Money" title="订舱费用">
    <template #buttons>
      <el-button :disabled="!canEdit" :icon="Plus" type="primary" @click="handleAdd()">新增</el-button>
      <el-button v-if="canAllocateFees" :icon="Coin" :loading="isAllocating" type="warning" @click="handleAllocateFees">费用分摊</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
    </template>
    <el-table :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无费用" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column v-slot="{ row }" align="center" label="操作" width="60">
        <app-array-editor-state :item="row" />
      </el-table-column>
      <el-table-column label="往来账户 *" min-width="140" align="center">
        <template #default="{ row }">
          <company-select v-if="row.isEditing && canEdit" v-model="row.item.companyId" placeholder="请选择往来账户" @change="markChanged(row)" />
          <span v-else>{{ row.item.companyVo?.shortName ?? row.item.companyVo?.name ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="货代公司" min-width="140" align="center">
        <template #default="{ row }">
          <forwarder-select-v2 v-if="row.isEditing && canEdit" v-model="row.item.forwarderId" clearable placeholder="请选择货代" @change="markChanged(row)" />
          <span v-else>{{ row.item.forwarderVo?.shortName ?? row.item.forwarderVo?.name ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="费用类型" min-width="120">
        <template #default="{ row }">
          <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.feeType" :dictionary="SysDictionary.FeeType" clearable placeholder="请选择" @change="markChanged(row)" />
          <app-dict-render v-else :dictionary="SysDictionary.FeeType" :value="row.item.feeType" />
        </template>
      </el-table-column>
      <el-table-column label="币种" width="90" align="center">
        <template #default="{ row }">
          <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.currency" :dictionary="bizDictionary.Currency" clearable placeholder="请选择" @change="markChanged(row)" />
          <app-dict-render v-else :dictionary="bizDictionary.Currency" :value="row.item.currency" />
        </template>
      </el-table-column>
      <el-table-column align="right" label="预计金额 *" min-width="120">
        <template #default="{ row }">
          <el-input-number v-if="row.isEditing && canEdit" v-model="row.item.expectedAmount" :min="0" :precision="2" class="w-full" controls-position="right" @change="markChanged(row)" />
          <span v-else>{{ row.item.expectedAmount != null ? utils.formatter.money(row.item.expectedAmount, { currency: row.item.currency }) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="160">
        <template #default="{ row }">
          <el-input v-if="row.isEditing && canEdit" v-model="row.item.remark" class="w-full" @input="markChanged(row)" />
          <span v-else>{{ row.item.remark || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="canEdit" align="center" fixed="right" label="操作" width="80">
        <template #default="{ row }">
          <el-button :icon="Delete" type="danger" @click="markDeleted(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import { Back, Check, Coin, Delete, Money, Plus } from '@element-plus/icons-vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { ShipmentFeeDto } from '@/application/model/dto/ShipmentFeeDto';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import utils from '@/framework/util/Utils.ts';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import ForwarderSelectV2 from '@/application/view/support/select/ForwarderSelectV2.vue';

const props = defineProps<{
  booking: ShipmentBookingDto | null;
}>();

const emits = defineEmits<{ (e: 'updated', updated?: ShipmentBookingDto): void }>();

const loading = useLoading();
const isAllocating = ref(false);

const canEdit = computed(() => {
  const status = props.booking?.status;
  return status === 'WAREHOUSED' && props.booking?.$action?.editFees;
});

const canAllocateFees = computed(() => {
  const status = props.booking?.status;
  return status === 'WAREHOUSED' && props.booking?.feeAllocationMethod;
});

const {
  markChanged,
  markDeleted,
  startEdit,
  addItem,
  merge,
  restore,
  initial,
  editableItems,
  isAnyEditing,
} = useArrayEditor<ShipmentFeeDto>([]);

watch(
  () => [props.booking?.id],
  async () => {
    if (props.booking?.id) {
      const fees = await shipmentBookingApi.findFees(props.booking.id);
      initial(fees && fees.length ? [...fees] : []);
    } else {
      initial([]);
    }
  },
  { immediate: true }
);

async function cancelEdit() {
  if (editableItems.some((e: EditableItem<ShipmentFeeDto>) => e.isChanged || e.isDeleted)) {
    await notifier.messageConfirm('您对费用有更改未保存，确认要取消编辑吗？');
  }
  restore();
}

function handleAdd() {
  addItem({
    companyId: undefined,
    forwarderId: undefined,
    feeType: undefined,
    currency: undefined,
    expectedAmount: undefined,
    remark: undefined,
  });
  const newRow = editableItems[editableItems.length - 1];
  if (newRow) startEdit(newRow);
}

function handleRowDblClick(row: EditableItem<ShipmentFeeDto>) {
  if (!row.isEditing && canEdit.value) startEdit(row);
}

function getRowClass({ row }: { row: EditableItem<ShipmentFeeDto> }) {
    return row.isDeleted ? 'text-gray-300 line-through' : '';
  }

  async function handleAllocateFees() {
    if (!props.booking?.id) return;
    try {
      await notifier.messageConfirm('确认分摊费用？将根据分摊方式计算各出运明细的运输成本。');
      isAllocating.value = true;
      await shipmentBookingApi.allocateFees(props.booking.id);
      notifier.messageSuccess('费用分摊完成');
      emits('updated');
    } catch (e) {
      notifier.messageError((e as Error)?.message || '费用分摊失败');
    } finally {
      isAllocating.value = false;
    }
  }

  async function saveAll() {
  if (!props.booking?.id) return;

  const validItems = editableItems.filter((e: EditableItem<ShipmentFeeDto>) => !e.isDeleted);
  const invalidRows = validItems.filter((e: EditableItem<ShipmentFeeDto>) => !e.item.companyId || !e.item.expectedAmount || e.item.expectedAmount <= 0);
  if (invalidRows.length > 0) {
    notifier.messageError('往来账户和预计金额为必填项，预计金额必须大于0');
    return;
  }

  const payload = validItems.map((e: EditableItem<ShipmentFeeDto>) => e.item);
  try {
    loading.startLoading();
    await shipmentBookingApi.saveFees(props.booking.id, payload);
    merge();
    notifier.messageSuccess('费用已保存，系统已自动执行费用分摊');
    emits('updated');
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '保存失败');
  } finally {
    loading.finishLoading();
  }
}
</script>