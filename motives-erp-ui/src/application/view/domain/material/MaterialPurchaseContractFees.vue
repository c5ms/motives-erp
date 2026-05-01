<template>
  <app-panel :icon="Document" title="附加费用">
    <template #buttons>
      <el-button :icon="Refresh" :loading="loading.isLoading" @click="load()">刷新</el-button>
      <el-button :disabled="!canEdit" :icon="Plus" type="primary" @click="handleAdd()">新增</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" @click="cancelEdit()">取消</el-button>
    </template>

    <el-table :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无附加费用" row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column v-slot="{ row }" align="center" label="状态" width="60">
        <app-array-editor-state :item="row" />
      </el-table-column>

      <el-table-column v-slot="{ row }" label="费用类型" width="150">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.feeType" :dictionary="SysDictionary.FeeType" placeholder="请选择" size="small" @change="markChanged(row)" />
        <app-dict-render v-else :dictionary="SysDictionary.FeeType" :value="row.item.feeType" text />
      </el-table-column>

      <el-table-column v-slot="{ row }" align="right" label="金额" width="150">
        <rich-cell-editor v-if="row.isEditing && canEdit" v-model="row.item.amount" :is-editing="row.isEditing && canEdit" :precision="2" type="number" @change="markChanged(row)" />
        <span v-else>{{ utils.formatter.money(row.item.amount, { currency: props.contract?.currency }) }}</span>
      </el-table-column>

      <el-table-column v-slot="{ row }" label="备注">
        <rich-cell-editor v-if="row.isEditing && canEdit" v-model="row.item.remark" :is-editing="row.isEditing && canEdit" type="text" @change="markChanged(row)" />
        <span v-else>{{ row.item.remark || '-' }}</span>
      </el-table-column>

      <el-table-column v-if="canEdit" v-slot="{ row }" align="center" fixed="right" label="操作" width="80">
        <el-button :icon="Delete" type="danger" @click="markDeleted(row)">删除</el-button>
      </el-table-column>
    </el-table>

    <div class="text-right p-2 bg-gray-50 border border-gray-200 my-1 w-full">
      <span class="text-red-600 font-bold">费用合计：{{ utils.formatter.money(feeTotal, { currency: props.contract?.currency }) }}</span>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

import { Back, Check, Delete, Document, Plus, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import Notifier from '@/framework/util/Notifier';
import utils from '@/framework/util/Utils';
import BizDictionary from '@/application/dictionary/BizDictionary';
import materialPurchaseContractFeeApi from '@/application/api/materialPurchaseContractFeeApi';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor';
import { useLoading } from '@/framework/util/UseLoading';
import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto';
import type { MaterialPurchaseContractFeeDto } from '@/application/model/dto/MaterialPurchaseContractFeeDto';

const props = defineProps<{
  contract?: MaterialPurchaseContractDto;
}>();

const emits = defineEmits(['saved']);
const loading = useLoading();

const { markChanged, markDeleted, startEdit, addItem, getChangedItems, merge, restore, initial, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<MaterialPurchaseContractFeeDto>([]);

const canEdit = computed(() => !!props.contract?.$action?.edit);

const load = async () => {
  if (!props.contract?.id) {
    initial([]);
    return;
  }
  try {
    loading.startLoading();
    const data = await materialPurchaseContractFeeApi.list(props.contract.id);
    initial(data || []);
  } finally {
    loading.finishLoading();
  }
};

const handleAdd = () => {
  addItem({
    feeType: undefined,
    amount: undefined,
    remark: undefined,
  });
  const newRow = editableItems[editableItems.length - 1];
  if (newRow) startEdit(newRow);
};

const handleRowDblClick = (row: EditableItem<MaterialPurchaseContractFeeDto>) => {
  if (!row.isEditing && canEdit.value) startEdit(row);
};

const getRowClass = ({ row }: { row: EditableItem<MaterialPurchaseContractFeeDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};

const feeTotal = computed(() => editableItems.filter(r => !r.isDeleted).reduce((sum, r) => sum + (r.item.amount ?? 0), 0));

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('有更改未保存，确认取消？');
  }
  restore();
};

const saveAll = async () => {
  if (!props.contract?.id) return;

  for (let i = 0; i < editableItems.length; i++) {
    const row = editableItems[i];
    if (row.isDeleted) continue;
    if (!row.item.feeType) {
      Notifier.messageError(`第${i + 1}行：费用类型必填`);
      return;
    }
    if (row.item.amount == null || row.item.amount <= 0) {
      Notifier.messageError(`第${i + 1}行：金额必须大于0`);
      return;
    }
  }

  const { deleted, changed } = getChangedItems();

  try {
    loading.startLoading();

    if (deleted?.length) {
      for (const item of deleted) {
        if (item.id) {
          await materialPurchaseContractFeeApi.delete(props.contract.id, item.id);
        }
      }
    }

    if (changed?.length) {
      for (const item of changed) {
        await materialPurchaseContractFeeApi.save(props.contract.id, item);
      }
    }

    merge();
    Notifier.messageSuccess('保存成功');
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

watch(() => props.contract?.version, load, { immediate: true });
</script>
