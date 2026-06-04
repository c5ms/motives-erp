<template>
  <app-panel :icon="Money" title="运输费用">
    <template #buttons>
      <el-button :disabled="!canEdit" :icon="Plus" type="primary" @click="handleAdd()">新增</el-button>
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
      <el-table-column align="right" label="预估金额 *" min-width="120">
        <template #default="{ row }">
          <el-input-number v-if="row.isEditing && canEdit" v-model="row.item.expectedAmount" :min="0" :precision="2" class="w-full" controls-position="right" @change="markChanged(row)" />
          <span v-else>{{ row.item.expectedAmount != null ? utils.formatter.money(row.item.expectedAmount, { currency: row.item.currency }) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="实际金额" min-width="120">
        <template #default="{ row }">
          <el-input-number v-if="row.isEditing && canEdit" v-model="row.item.actualAmount" :min="0" :precision="2" class="w-full" controls-position="right" @change="markChanged(row)" />
          <span v-else>{{ row.item.actualAmount != null ? utils.formatter.money(row.item.actualAmount, { currency: row.item.currency }) : '-' }}</span>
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
import { computed, watch } from 'vue';
import { Back, Check, Delete, Money, Plus } from '@element-plus/icons-vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import type { TransportOrderDto } from '@/application/model/dto/TransportOrderDto';
import type { TransportFeeDto } from '@/application/model/dto/TransportFeeDto';
import transportOrderApi from '@/application/api/transportOrderApi.ts';
import notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import utils from '@/framework/util/Utils.ts';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import ForwarderSelectV2 from '@/application/view/support/select/ForwarderSelectV2.vue';

const props = defineProps<{
  order: TransportOrderDto | null;
}>();

const emits = defineEmits<{ (e: 'updated', updated?: TransportOrderDto): void }>();

const loading = useLoading();

const canEdit = computed(() => !!props.order?.id);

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
} = useArrayEditor<TransportFeeDto>([]);

watch(
  () => [props.order?.id],
  async () => {
    if (props.order?.id) {
      const fees = await transportOrderApi.findFees(props.order.id);
      initial(fees && fees.length ? [...fees] : []);
    } else {
      initial([]);
    }
  },
  { immediate: true }
);

async function cancelEdit() {
  if (editableItems.some((e: EditableItem<TransportFeeDto>) => e.isChanged || e.isDeleted)) {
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
    actualAmount: undefined,
    remark: undefined,
  });
  const newRow = editableItems[editableItems.length - 1];
  if (newRow) startEdit(newRow);
}

function handleRowDblClick(row: EditableItem<TransportFeeDto>) {
  if (!row.isEditing && canEdit.value) startEdit(row);
}

function getRowClass({ row }: { row: EditableItem<TransportFeeDto> }) {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
}

async function saveAll() {
  if (!props.order?.id) return;

  const validItems = editableItems.filter((e: EditableItem<TransportFeeDto>) => !e.isDeleted);
  const invalidRows = validItems.filter((e: EditableItem<TransportFeeDto>) => !e.item.companyId || !e.item.expectedAmount || e.item.expectedAmount <= 0);
  if (invalidRows.length > 0) {
    notifier.messageError('往来账户和预估金额为必填项，预估金额必须大于0');
    return;
  }

  const payload = validItems.map((e: EditableItem<TransportFeeDto>) => e.item);
  try {
    loading.startLoading();
    await transportOrderApi.saveFees(props.order.id, payload);
    merge();
    notifier.messageSuccess('已保存');
    emits('updated');
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '保存失败');
  } finally {
    loading.finishLoading();
  }
}
</script>