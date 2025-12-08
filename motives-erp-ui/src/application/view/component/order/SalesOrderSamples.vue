<template>
  <app-panel title="样品明细" :icon="TableFile">
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && salesOrderUtils.canEdit(salesOrder)">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addNew()" v-if="salesOrderUtils.canEdit(salesOrder)">添加</el-button>
    </template>
    <div class="relative">
      <el-table :data="editableSamples" border empty-text="暂无样品明细" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick" native-scrollbar>
        <el-table-column label="样品类型" prop="item.name" width="150" header-align="center" v-slot="{row}" fixed="left">
          <inline-editor v-model="row.item.name" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="markChanged(row)"/>
        </el-table-column>
        <el-table-column label="交付时间" prop="item.deliveryTime" width="150" header-align="center" v-slot="{row}">
          <el-date-picker v-if="row.isEditing && salesOrderUtils.canEdit(salesOrder)"
                          v-model="row.item.deliveryTime"
                          type="date"
                          value-format="YYYY-MM-DD"
                          format="YYYY-MM-DD"
                          placeholder="选择日期"
                          clearable
                          style="width: 100%"/>
          <span v-else>{{ row.item.deliveryTime }}</span>
        </el-table-column>
        <el-table-column label="颜色"  prop="item.color" width="150" header-align="center" v-slot="{row}">
          <inline-editor v-model="row.item.color" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="markChanged(row)"/>
        </el-table-column>
        <el-table-column label="尺码" prop="item.size" width="150" header-align="center" v-slot="{row}">
          <inline-editor v-model="row.item.size" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="markChanged(row)"/>
        </el-table-column>
        <el-table-column label="数量" prop="item.originalQuantity" width="150" align="right" header-align="center" v-slot="{row}">
          <inline-editor v-model="row.item.originalQuantity" type="number" :precision="0" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="markChanged(row)"/>
        </el-table-column>
        <el-table-column label="是否收费" prop="item.isCharge" width="150" align="center" header-align="center" v-slot="{row}">
          <el-select v-if="row.isEditing && salesOrderUtils.canEdit(salesOrder)" v-model="row.item.isCharge" @change="markChanged(row)" style="width: 100%" clearable>
            <el-option label="免费" :value="false"/>
            <el-option label="收费" :value="true"/>
          </el-select>
          <span v-else>{{ row.item.isCharge ? '收费' : '免费' }}</span>
        </el-table-column>
        <el-table-column label="备注" prop="item.remark" width="305" header-align="center" v-slot="{row}">
          <inline-editor v-model="row.item.remark" :is-editing="row.isEditing && salesOrderUtils.canEdit(salesOrder)" @change="markChanged(row)"/>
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
      <sales-order-item-stat-line :items="editableSamples.filter(item => !item.isDeleted).map(item => item.item)" :unit-price="salesOrder.unitPrice" :currency="salesOrder.currency"/>
    </div>
  </app-panel>
</template>

<script setup lang="ts">
import {computed} from "vue";
import {Back, Check, Copy, Delete, Edit, Plus, TableFile} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import salesOrderApi from "@/application/api/salesOrderApi.ts";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto";
import type {SalesOrderSampleDto} from "@/application/model/dto/SalesOrderSampleDto";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import salesOrderUtils from "@/application/service/SalesOrderService.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import SalesOrderItemStatLine from "@/application/view/component/order/SalesOrderItemStatLine.vue";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";

const props = defineProps<{
  salesOrder: SalesOrderDto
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
} = useArrayEditor<SalesOrderSampleDto>(props.salesOrder.samples || [])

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
        Notifier.messageWarning(`第${i+1}行：样品类型不能为空`);
        return;
      }
      if (!item.color || item.color.trim() === '') {
        Notifier.messageWarning(`第${i+1}行：颜色不能为空`);
        return;
      }
      if (!item.size || item.size.trim() === '') {
        Notifier.messageWarning(`第${i+1}行：尺码不能为空`);
        return;
      }
      if (item.originalQuantity === null || item.originalQuantity === undefined || item.originalQuantity <= 0) {
        Notifier.messageWarning(`第${i + 1}行：数量不能为空且必须大于0`);
        return;
      }
    }

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await salesOrderApi.deleteSamples(props.salesOrder.id!, ids)
    }

    if (changed.length > 0) {
      const samplesWithType = changed.map(item => ({ ...item}));
      const saved = await salesOrderApi.saveSamples(props.salesOrder.id!, samplesWithType);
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
  } as SalesOrderSampleDto);
}

const copyOne = (idx: number, from: SalesOrderSampleDto) => {
  const cloned = XEUtils.clone(from, true) as SalesOrderSampleDto
  delete cloned.id
  insertItem(idx + 1, cloned)
}

const handleRowDblClick = (row: EditableItem<SalesOrderSampleDto>) => {
  if (salesOrderUtils.canEdit(props.salesOrder) && !row.isEditing) {
    startEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<SalesOrderSampleDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>


