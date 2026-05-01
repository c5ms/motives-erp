<template>
  <app-panel :icon="Document" title="附加费用">
    <template #buttons>
      <el-button :icon="Refresh" :loading="loading.isLoading" type="primary" @click="loadExtraFees()">刷新</el-button>
      <el-button :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAdd()">新增</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
    </template>
    <el-table :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无附加费用" row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column v-slot="{ row }" align="center" label="操作" width="60">
        <app-array-editor-state :item="row" />
      </el-table-column>
      <el-table-column v-slot="{ row }" align="center" label="费用类型">
        <app-dict-select v-if="row.isEditing" v-model="row.item.feeType" :dictionary="SysDictionary.FeeType" clearable placeholder="请选择费用类型" @change="markChanged(row)" />
        <app-dict-render v-else :dictionary="SysDictionary.FeeType" :value="row.item.feeType" />
      </el-table-column>
      <el-table-column v-slot="{ row }" align="right" label="费用金额">
        <rich-cell-editor v-if="row.isEditing" v-model="row.item.amount" :is-editing="row.isEditing" :precision="2" type="number" @change="markChanged(row)" />
        <span v-else>{{ row.item.amount != null ? utils.formatter.money(row.item.amount, { currency: currency }) : '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="备注">
        <rich-cell-editor v-if="row.isEditing" v-model="row.item.remark" :is-editing="row.isEditing" type="text" @change="markChanged(row)" />
        <span v-else>{{ row.item.remark || '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{ row }" align="center" fixed="right" label="操作" width="130">
        <el-button-group>
          <el-button :disabled="row.isEditing" :icon="Edit" type="primary" @click="handleStartEdit(row)" />
          <el-button :icon="Delete" type="danger" @click="markDeleted(row)" />
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

import { Back, Check, Delete, Document, Edit, Plus, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import type { ProductionContractFeeDto } from '@/application/model/dto/ProductionContractFeeDto';
import productionContractApi from '@/application/api/productionContractApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import utils from '@/framework/util/Utils.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';

const props = defineProps<{
  schedule: ProductionScheduleDto;
}>();

const loading = useLoading();
const emits = defineEmits(['saved']);

const { markChanged, markDeleted, startEdit, addItem, getChangedItems, merge, restore, initial, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<ProductionContractFeeDto>([]);

const currency = computed(() => props.schedule?.currency || props.schedule.contract?.paymentCurrency || 'CNY');

const loadExtraFees = async () => {
  if (!props.schedule?.id) {
    initial([]);
    return;
  }
  try {
    loading.startLoading();
    const fees = await productionContractApi.listScheduleFees(props.schedule.id);
    initial(fees || []);
  } catch (e) {
    console.error('加载附加费用失败:', e);
    initial([]);
  } finally {
    loading.finishLoading();
  }
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对附加费用有更改未保存，您确认要取消编辑吗？');
  }
  restore();
};

const saveAll = async () => {
  try {
    loading.startLoading();
    const { deleted, changed } = getChangedItems();

    if (editableItems && editableItems.length > 0) {
      for (let i = 0; i < editableItems.length; i++) {
        const editableItem = editableItems[i];
        if (editableItem.isDeleted) continue;

        const item = editableItem.item;
        if (item.amount == null || item.amount < 0) {
          Notifier.messageError(`第${i + 1}行：附加费用必填且必须大于等于 0`);
          return;
        }
      }
    }

    if (deleted && deleted.length > 0) {
      for (const item of deleted) {
        if (item && item.id && props.schedule?.id) {
          await productionContractApi.deleteScheduleFee(props.schedule.id, item.id);
        }
      }
    }

    if (changed && changed.length > 0) {
      if (props.schedule?.id) {
        for (const item of changed) {
          item.scheduleId = props.schedule.id;
          await productionContractApi.saveScheduleFee(props.schedule.id, item);
        }
      }
    }

    merge();
    Notifier.messageSuccess('附加费用已保存');
    emits('saved');
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存附加费用失败:', e);
      Notifier.messageError('保存失败：' + (e as Error).message);
    }
  } finally {
    loading.finishLoading();
  }
};

const handleAdd = () => {
  const newFee: ProductionContractFeeDto = {
    scheduleId: props.schedule?.id,
    feeType: undefined,
    amount: undefined,
    remark: undefined,
  };
  addItem(newFee);
  const newRow = editableItems.find(item => !item.item.id && item.item === newFee);
  if (newRow) {
    startEdit(newRow);
  }
};

const handleStartEdit = (row: EditableItem<ProductionContractFeeDto>) => {
  startEdit(row);
};

const handleRowDblClick = (row: EditableItem<ProductionContractFeeDto>) => {
  if (!row.isEditing) {
    handleStartEdit(row);
  }
};

const getRowClass = ({ row }: { row: EditableItem<ProductionContractFeeDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};

watch(
  () => props.schedule?.id,
  () => {
    loadExtraFees();
  },
  { immediate: true },
);
</script>
