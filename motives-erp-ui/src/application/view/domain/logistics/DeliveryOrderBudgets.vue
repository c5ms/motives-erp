<template>
  <div class="flex flex-col gap-2">
    <div class="flex justify-end gap-2">
      <el-button v-if="canEdit" :icon="Plus" :loading="loading" type="primary" @click="handleAdd">新增</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading" type="success" @click="saveAll">保存</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading" type="primary" @click="cancelEdit">取消</el-button>
    </div>
    <el-table :data="editableItems.filter(item => !item.isDeleted)" border empty-text="暂无预计费用" :row-key="getRowKey" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="费用类型" width="160" align="center">
        <template #default="{row}">
          <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.feeType" :dictionary="BizDictionary.FeeType" clearable placeholder="请选择" @change="markChanged(row)"/>
          <app-dict-render v-else :dictionary="BizDictionary.FeeType" :value="row.item.feeType"/>
        </template>
      </el-table-column>
      <el-table-column label="币种" width="100" align="center">
        <template #default="{row}">
          <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.currency" :dictionary="BizDictionary.Currency" clearable placeholder="请选择" @change="markChanged(row)"/>
          <app-dict-render v-else :dictionary="BizDictionary.Currency" :value="row.item.currency"/>
        </template>
      </el-table-column>
      <el-table-column label="预计金额" width="140" align="right">
        <template #default="{row}">
          <el-input-number v-if="row.isEditing && canEdit" v-model="row.item.expectedAmount" :controls="false" :min="0" :precision="2" style="width:100%" @change="markChanged(row)"/>
          <span v-else>{{ row.item.expectedAmount != null ? utils.formatter.money(row.item.expectedAmount, { currency: row.item.currency }) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="120">
        <template #default="{row}">
          <el-input v-if="row.isEditing && canEdit" v-model.trim="row.item.remark" clearable @change="markChanged(row)"/>
          <span v-else>{{ row.item.remark || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="canEdit" label="操作" width="100" align="center" fixed="right">
        <template #default="{row}">
          <el-button-group>
            <el-button :disabled="row.isEditing" :icon="Edit" type="primary" @click="startEdit(row)"/>
            <el-button :icon="Delete" type="danger" @click="markDeleted(row)">删除</el-button>
          </el-button-group>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import {Back, Check, Delete, Edit, Plus} from "@icon-park/vue-next";
import type DeliveryOrderBudgetDto from "@/application/model/dto/DeliveryOrderBudgetDto.ts";
import type DeliveryOrderDto from "@/application/model/dto/DeliveryOrderDto.ts";
import deliveryOrderApi from "@/application/api/deliveryOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import utils from "@/framework/util/Utils.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import DeliveryOrderStatus from "@/application/model/enums/DeliveryOrderStatus.ts";

const props = defineProps<{
  order: DeliveryOrderDto;
}>();

const emits = defineEmits(['saved']);

const loading = ref(false);
const canEdit = computed(() => props.order?.status === DeliveryOrderStatus.DRAFT.name);

const {
  markChanged,
  markDeleted,
  startEdit,
  addItem,
  restore,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange,
} = useArrayEditor<DeliveryOrderBudgetDto>(props.order?.budgets ?? []);

let newRowCounter = 0;
function getRowKey(row: EditableItem<DeliveryOrderBudgetDto>) {
  if (row.item?.id != null) return row.item.id;
  if (!(row.item as any)._tempId) (row.item as any)._tempId = `new-${++newRowCounter}`;
  return (row.item as any)._tempId;
}

watch(() => props.order?.budgets, (val) => {
  initial(val ?? []);
}, { deep: true, immediate: true });

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对预计费用有未保存的修改，确认要取消吗？');
  }
  restore();
};

const saveAll = async () => {
  if (!props.order?.id) {
    Notifier.messageWarning('请先保存货运单');
    return;
  }
  const toSave = editableItems.filter((e: EditableItem<DeliveryOrderBudgetDto>) => !e.isDeleted);
  for (let i = 0; i < toSave.length; i++) {
    const e = toSave[i];
    if (!e.item.feeType) {
      Notifier.messageError(`第${i + 1}行：费用类型必填`);
      return;
    }
    if (e.item.expectedAmount == null || Number(e.item.expectedAmount) < 0) {
      Notifier.messageError(`第${i + 1}行：预计金额必填且不能小于0`);
      return;
    }
  }
  const list = toSave.map((e: EditableItem<DeliveryOrderBudgetDto>) => ({
    id: e.item.id,
    version: e.item.version,
    deliveryOrderId: props.order!.id,
    feeType: e.item.feeType,
    currency: e.item.currency,
    expectedAmount: e.item.expectedAmount,
    remark: e.item.remark,
  }));
  loading.value = true;
  try {
    const updated = await deliveryOrderApi.updateBudgets(props.order.id, list);
    initial(updated?.budgets ?? []);
    Notifier.messageSuccess('预计费用已保存');
    emits('saved');
  } catch (e) {
    Notifier.messageError('保存失败');
  } finally {
    loading.value = false;
  }
};

const handleAdd = () => {
  const newItem: DeliveryOrderBudgetDto = {
    feeType: undefined,
    currency: props.order?.currency ?? undefined,
    expectedAmount: undefined,
    remark: undefined,
  };
  addItem(newItem);
  const newRow = editableItems.find((e: EditableItem<DeliveryOrderBudgetDto>) => e.item === newItem);
  if (newRow) startEdit(newRow);
};

const handleRowDblClick = (row: EditableItem<DeliveryOrderBudgetDto>) => {
  if (!row.isEditing && canEdit.value) startEdit(row);
};
</script>
