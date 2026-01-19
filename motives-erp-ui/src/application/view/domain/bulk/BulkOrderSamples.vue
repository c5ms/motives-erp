<template>
  <app-panel :icon="TableFile" title="样品明细">
    <template #buttons>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="!isAnyEditing && BulkOrderService.canEdit(bulkOrder)" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
      <el-button v-if="BulkOrderService.canEdit(bulkOrder)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addNew()">添加</el-button>
    </template>
    <div class="relative">
      <el-table :data="editableSamples" :row-class-name="getRowClass" border empty-text="暂无样品明细" @row-dblclick="handleRowDblClick">
        <el-table-column v-slot="{row}" fixed="left" header-align="center" label="样品类型" prop="item.name" width="150">
          <rich-cell-editor v-model="row.item.name" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" @change="markChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row}" header-align="center" label="交付时间" prop="item.deliveryTime" width="150">
          <el-date-picker v-if="row.isEditing && BulkOrderService.canEdit(bulkOrder)"
                          v-model="row.item.deliveryTime"
                          clearable
                          format="YYYY-MM-DD"
                          placeholder="选择日期"
                          style="width: 100%"
                          type="date"
                          value-format="YYYY-MM-DD"/>
          <span v-else>{{ row.item.deliveryTime }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" header-align="center" label="颜色" prop="item.color" width="150">
          <rich-cell-editor v-model="row.item.color" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" @change="markChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row}" header-align="center" label="尺码" prop="item.size" width="150">
          <rich-cell-editor v-model="row.item.size" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" @change="markChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" header-align="center" label="数量" prop="item.originalQuantity" width="150">
          <rich-cell-editor v-model="row.item.originalQuantity" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" :precision="0" type="number" @change="markChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row}" align="center" header-align="center" label="是否收费" prop="item.isCharge" width="150">
          <el-select v-if="row.isEditing && BulkOrderService.canEdit(bulkOrder)" v-model="row.item.isCharge" clearable style="width: 100%" @change="markChanged(row)">
            <el-option :value="false" label="免费"/>
            <el-option :value="true" label="收费"/>
          </el-select>
          <span v-else>{{ row.item.isCharge ? '收费' : '免费' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" header-align="center" label="备注" prop="item.remark" width="305">
          <rich-cell-editor v-model="row.item.remark" :is-editing="row.isEditing && BulkOrderService.canEdit(bulkOrder)" @change="markChanged(row)"/>
        </el-table-column>
        <el-table-column v-slot="{row,$index}" align="center" fixed="right" header-align="center" label="操作" width="160">
          <app-array-editor-state :item="row"/>
          <el-button-group>
            <el-button :disabled="row.isEditing || !BulkOrderService.canEdit(bulkOrder)" :icon="Edit" type="primary" @click="startEdit(row)"/>
            <el-button :disabled="!BulkOrderService.canEdit(bulkOrder)" :icon="Copy" type="primary" @click="copyOne($index,row.item)"/>
            <el-button :disabled="!BulkOrderService.canEdit(bulkOrder)" :icon="Delete" type="warning" @click="markDeleted(row)"/>
          </el-button-group>
        </el-table-column>
      </el-table>
      <bulk-order-item-stat-line :currency="bulkOrder.currency" :items="editableSamples.filter(item => !item.isDeleted).map(item => item.item)" :unit-price="bulkOrder.unitPrice"/>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import {Back, Check, Copy, Delete, Edit, Plus, TableFile} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import bulkOrderApi from "@/application/api/bulkOrderApi.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import type BulkOrderSampleDto from "@/application/model/dto/BulkOrderSampleDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import BulkOrderService from "@/application/service/BulkOrderService.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import BulkOrderItemStatLine from "@/application/view/domain/bulk/BulkOrderItemStatLine.vue";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";

const props = defineProps<{
  bulkOrder: BulkOrderDto
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])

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
  editableItems: editableSamples,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<BulkOrderSampleDto>(props.bulkOrder.samples || [])

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对样品明细有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()

    const {deleted, changed} = getChangedItems()
    for (let i = 0; i < editableSamples.length; i++) {
      const item = editableSamples[i].item;
      if (!item.name || item.name.trim() === '') {
        Notifier.messageWarning(`第${i + 1}行：样品类型不能为空`);
        return;
      }
      if (!item.color || item.color.trim() === '') {
        Notifier.messageWarning(`第${i + 1}行：颜色不能为空`);
        return;
      }
      if (!item.size || item.size.trim() === '') {
        Notifier.messageWarning(`第${i + 1}行：尺码不能为空`);
        return;
      }
      if (item.originalQuantity === null || item.originalQuantity === undefined || item.originalQuantity <= 0) {
        Notifier.messageWarning(`第${i + 1}行：数量不能为空且必须大于0`);
        return;
      }
    }

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await bulkOrderApi.deleteSamples(props.bulkOrder.id!, ids)
    }

    if (changed.length > 0) {
      const samplesWithType = changed.map(item => ({...item}));
      const saved = await bulkOrderApi.saveSamples(props.bulkOrder.id!, samplesWithType);
      XEUtils.merge(changed!, saved)
    }

    emits('saved')
    merge()
    Notifier.messageSuccess("样品明细已保存")
  } catch (e) {
    console.error('保存样品明细失败:', e)
    Notifier.messageError("保存失败: " + (e as Error).message)
  } finally {
    loading.finishLoading();
  }
}

const addNew = () => {
  addItem({
    originalQuantity: 0,
    isCharge: false
  } as BulkOrderSampleDto);
}

const copyOne = (idx: number, from: BulkOrderSampleDto) => {
  const cloned = XEUtils.clone(from, true) as BulkOrderSampleDto
  delete cloned.id
  insertItem(idx + 1, cloned)
}

const handleRowDblClick = (row: EditableItem<BulkOrderSampleDto>) => {
  if (BulkOrderService.canEdit(props.bulkOrder) && !row.isEditing) {
    startEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<BulkOrderSampleDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>


