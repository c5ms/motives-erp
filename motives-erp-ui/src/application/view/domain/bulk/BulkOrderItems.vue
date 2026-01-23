<template>
  <app-panel :icon="TableFile" title="订单明细">
    <template #buttons>
      <el-button v-if="BulkOrderService.canEdit(bulkOrder)" :icon="List" :loading="loading.isLoading" type="primary" @click="showCartesianDialog = true">笛卡尔积</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="!isAnyEditing && BulkOrderService.canEdit(bulkOrder)" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
      <el-button v-if="BulkOrderService.canEdit(bulkOrder)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addNew()">添加</el-button>
    </template>
    <div class="relative">
      <el-table :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无订单明细" @row-dblclick="handleRowDblClick">
        <el-table-column  label="#" prop="item.id" width="120"/>
        <el-table-column v-slot="{row}" label="颜色" prop="item.color" width="120">
          <rich-cell-editor v-model="row.item.color" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row}" label="外文颜色" prop="item.colorEn" width="120">
          <rich-cell-editor v-model="row.item.colorEn" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row}" label="色号" prop="item.colorCode" width="120">
          <rich-cell-editor v-model="row.item.colorCode" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row}" label="尺码" prop="item.size" width="120">
          <rich-cell-editor v-model="row.item.size" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="订单数量" prop="item.originalQuantity" width="120">
          <rich-cell-editor v-model="row.item.originalQuantity" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" :precision="0" type="number" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="加裁数量" prop="item.cuttingQuantity" width="120">
          <rich-cell-editor v-model="row.item.cuttingQuantity" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" :precision="0" type="number" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="总数量" prop="item.totalQuantity" width="120">
          <span>{{ row.item.totalQuantity ?? '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="加裁率(%)" prop="item.cuttingRate" width="120">
          <span>{{ row.item.cuttingRate ?? '-' }}%</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="备注" prop="item.remark" width="245">
          <rich-cell-editor v-model="row.item.remark" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" @change="() => onItemChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row,$index}" align="center" fixed="right" label="操作" width="160">
          <app-array-editor-state :item="row"/>
          <el-button-group>
            <el-button :disabled="row.isEditing || !BulkOrderService.canEdit(bulkOrder)" :icon="Edit" type="primary" @click="startEdit(row)"/>
            <el-button :disabled="!BulkOrderService.canEdit(bulkOrder)" :icon="Copy" type="primary" @click="copyOne($index,row.item)"/>
            <el-button :disabled="!BulkOrderService.canEdit(bulkOrder)" :icon="Delete" type="warning" @click="markDeleted(row)"/>
          </el-button-group>
        </el-table-column>
      </el-table>
      <bulk-order-item-stat-line :currency="bulkOrder.currency" :items="editableItems.filter(item => !item.isDeleted).map(item => item.item)" :unit-price="bulkOrder.unitPrice"/>
    </div>
    <bulk-order-item-cartesian-dialog v-model="showCartesianDialog" @confirm="handleCartesianConfirm"/>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref} from "vue";
import {Back, Check, Copy, Delete, Edit, List, Plus, TableFile} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import bulkOrderApi from "@/application/api/bulkOrderApi.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import type BulkOrderItemDto from "@/application/model/dto/BulkOrderItemDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import BulkOrderService from "@/application/service/BulkOrderService.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import BulkOrderItemStatLine from "@/application/view/domain/bulk/BulkOrderItemStatLine.vue";
import BulkOrderItemCartesianDialog from "@/application/view/domain/bulk/BulkOrderItemCartesianDialog.vue";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";

const props = defineProps<{
  bulkOrder: BulkOrderDto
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
} = useArrayEditor<BulkOrderItemDto>(props.bulkOrder.items!)

const updateItemDerivedValues = (item: BulkOrderItemDto) => {
  const originalQuantity = item.originalQuantity || 0
  const cuttingQuantity = item.cuttingQuantity || 0
  item.totalQuantity = originalQuantity + cuttingQuantity
  if (originalQuantity > 0 && cuttingQuantity) {
    item.cuttingRate = Number(((cuttingQuantity / originalQuantity) * 100).toFixed(2))
  } else {
    item.cuttingRate = 0
  }
}

const onItemChanged = (row: EditableItem<BulkOrderItemDto>) => {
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
      await bulkOrderApi.deleteItems(props.bulkOrder.id!, ids)
    }

    if (changed.length > 0) {
      const itemsWithType = changed.map(item => ({...item}));
      const savedItems = await bulkOrderApi.saveItems(props.bulkOrder.id!, itemsWithType);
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
  } as BulkOrderItemDto);
}

const copyOne = (idx: number, from: BulkOrderItemDto) => {
  const cloned = XEUtils.clone(from, true) as BulkOrderItemDto
  delete cloned.id
  insertItem(idx + 1, cloned)
}

const handleRowDblClick = (row: EditableItem<BulkOrderItemDto>) => {
  if (BulkOrderService.canEdit(props.bulkOrder) && !row.isEditing) {
    startEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<BulkOrderItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const handleCartesianConfirm = (sizes: string[]) => {
  sizes.forEach(size => {
    addItem({
      size: size,
      originalQuantity: 0,
      cuttingQuantity: 0
    } as BulkOrderItemDto);
  })
  Notifier.messageSuccess(`已添加${sizes.length}个订单明细项`)
}
</script>
