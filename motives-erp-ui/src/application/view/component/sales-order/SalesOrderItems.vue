<template>
  <app-panel title="订单明细" :icon="TableFile">
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="List" @click="showCartesianDialog = true" v-if="salesOrderUtils.canEdit(salesOrder)">笛卡尔积</el-button>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && salesOrderUtils.canEdit(salesOrder)">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addNew()" v-if="salesOrderUtils.canEdit(salesOrder)">添加</el-button>
    </template>
    <div class="relative">
      <el-table :data="editableItems" border empty-text="暂无订单明细" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick" native-scrollbar>
        <el-table-column label="颜色" prop="item.color" width="120" header-align="center" v-slot="{row}" fixed="left">
          <inline-editor v-model="row.item.color" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column label="外文颜色" prop="item.colorEn" width="120" header-align="center" v-slot="{row}">
          <inline-editor v-model="row.item.colorEn" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column label="色号" prop="item.colorCode" width="120" header-align="center" v-slot="{row}">
          <inline-editor v-model="row.item.colorCode" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column label="尺码" prop="item.size" width="120" header-align="center" v-slot="{row}">
          <inline-editor v-model="row.item.size" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column label="订单数量" prop="item.originalQuantity" width="120" align="right" header-align="center" v-slot="{row}">
          <inline-editor v-model="row.item.originalQuantity" type="number" :precision="0" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column label="加裁数量" prop="item.cuttingQuantity" width="120" align="right" header-align="center" v-slot="{row}">
          <inline-editor v-model="row.item.cuttingQuantity" type="number" :precision="0" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column label="总数量" prop="item.totalQuantity" width="120" align="right" header-align="center" v-slot="{row}">
          <span>{{ row.item.totalQuantity ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="加裁率(%)" prop="item.cuttingRate" width="120" align="right" header-align="center" v-slot="{row}">
          <span>{{ row.item.cuttingRate ?? '-' }}%</span>
        </el-table-column>
        <el-table-column label="备注" prop="item.remark" width="245" header-align="center" v-slot="{row}">
          <inline-editor v-model="row.item.remark" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" header-align="center" v-slot="{row,$index}" fixed="right">
          <app-array-editor-state :item="row"/>
          <el-button-group>
            <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing || !salesOrderUtils.canEdit(salesOrder)"/>
            <el-button type="primary" :icon="Copy" @click="copyOne($index,row.item)" :disabled="!salesOrderUtils.canEdit(salesOrder)"/>
            <el-button type="warning" :icon="Delete" @click="markDeleted(row)" :disabled="!salesOrderUtils.canEdit(salesOrder)"/>
          </el-button-group>
        </el-table-column>
      </el-table>
      <sales-order-item-stat-line :items="editableItems.filter(item => !item.isDeleted).map(item => item.item)" :unit-price="salesOrder.unitPrice" :currency="salesOrder.currency"/>
    </div>
    <sales-order-item-cartesian-dialog v-model="showCartesianDialog" @confirm="handleCartesianConfirm"/>
  </app-panel>
</template>

<script setup lang="ts">
import {ref} from "vue";
import {Back, Check, Copy, Delete, Edit, List, Plus, TableFile} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import salesOrderApi from "@/application/api/salesOrderApi.ts";
import type SalesOrderDto from "@/application/model/dto/SalesOrderDto";
import type SalesOrderItemDto from "@/application/model/dto/SalesOrderItemDto";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import salesOrderUtils from "@/application/service/SalesOrderService.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import SalesOrderItemStatLine from "@/application/view/component/sales-order/SalesOrderItemStatLine.vue";
import SalesOrderItemCartesianDialog from "@/application/view/component/sales-order/SalesOrderItemCartesianDialog.vue";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";

const props = defineProps<{
  salesOrder: SalesOrderDto
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const showCartesianDialog = ref(false)

const {
  markChanged,
  markDeleted,
  startEdit,
  startEditAll,
  addItem,
  insertItem,
  getChangedItems,
  merge,
  restore,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<SalesOrderItemDto>(props.salesOrder.items!)

const updateItemDerivedValues = (item: SalesOrderItemDto) => {
  const originalQuantity = item.originalQuantity || 0
  const cuttingQuantity = item.cuttingQuantity || 0
  item.totalQuantity = originalQuantity + cuttingQuantity
  if (originalQuantity > 0 && cuttingQuantity) {
    item.cuttingRate = Number(((cuttingQuantity / originalQuantity) * 100).toFixed(2))
  } else {
    item.cuttingRate = 0
  }
}

const onItemChanged = (row: EditableItem<SalesOrderItemDto>) => {
  updateItemDerivedValues(row.item)
  markChanged(row)
}

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对订单明细有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()
    const {deleted, changed} = getChangedItems()
    for (let i = 0; i < editableItems.length; i++) {
      const item = editableItems[i].item;
      if (!item.color || item.color.trim() === '') {
        Notifier.messageWarning(`第${i + 1}行：颜色不能为空`);
        return;
      }
      if (!item.size || item.size.trim() === '') {
        Notifier.messageWarning(`第${i + 1}行：尺码不能为空`);
        return;
      }
      if (item.originalQuantity === null || item.originalQuantity === undefined || item.originalQuantity <= 0) {
        Notifier.messageWarning(`第${i + 1}行：订单数量不能为空且必须大于0`);
        return;
      }
    }

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await salesOrderApi.deleteItems(props.salesOrder.id!, ids)
    }

    if (changed.length > 0) {
      const itemsWithType = changed.map(item => ({...item}));
      const savedItems = await salesOrderApi.saveItems(props.salesOrder.id!, itemsWithType);
      XEUtils.merge(changed!, savedItems)
    }

    emits('saved')
    merge()
    Notifier.messageSuccess("订单明细已保存")
  } catch (e) {
    console.error('保存订单明细失败:', e)
    Notifier.messageError("保存失败: " + (e as Error).message)
  } finally {
    loading.finishLoading();
  }
}

const addNew = () => {
  addItem({
    originalQuantity: 0,
    cuttingQuantity: 0
  } as SalesOrderItemDto);
}

const copyOne = (idx: number, from: SalesOrderItemDto) => {
  const cloned = XEUtils.clone(from, true) as SalesOrderItemDto
  delete cloned.id
  insertItem(idx + 1, cloned)
}

const handleRowDblClick = (row: EditableItem<SalesOrderItemDto>) => {
  if (salesOrderUtils.canEdit(props.salesOrder) && !row.isEditing) {
    startEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<SalesOrderItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const handleCartesianConfirm = (sizes: string[]) => {
  sizes.forEach(size => {
    addItem({
      size: size,
      originalQuantity: 0,
      cuttingQuantity: 0
    } as SalesOrderItemDto);
  })
  Notifier.messageSuccess(`已添加${sizes.length}个订单明细项`)
}
</script>
