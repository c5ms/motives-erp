<template>
  <app-panel :icon="List">
    <template #title>
      <span>收料单条目</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="handleSaveItems" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && permissions.edit()">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="handleCancelEdit" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddSchedule()" :disabled="!permissions.add()">添加物料采购计划</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无收料单条目"  row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="物料采购计划ID" prop="item.scheduleId" width="120" align="right"/>
      <el-table-column label="订单编号" prop="item.bulkOrder.no" width="120" v-slot="{row}">
        <bulk-order-link v-if="row.item.bulkOrder?.no" :no="row.item.bulkOrder.no"/>
      </el-table-column>
      <el-table-column label="客户订单号" width="150" v-slot="{row}">
        {{ row.item.bulkOrder?.customerOrderNo }}{{ row.item.bulkOrder?.customerOrderItemNo ? '-' + row.item.bulkOrder.customerOrderItemNo : '' }}
      </el-table-column>
      <el-table-column label="款号" prop="item.bulkOrder.styleNo" width="100"/>
      <el-table-column label="订单交期" prop="item.bulkOrder.deliveryDate" width="100" align="center" :formatter="formatOrderDeliveryDate"/>
      <el-table-column label="物料" prop="item.material.name" width="150"/>
      <el-table-column label="物料颜色" prop="item.schedule.materialColor" width="100"/>
      <el-table-column label="物料规格" prop="item.schedule.materialSize" width="100"/>
      <el-table-column label="供应商" prop="item.supplier.shortName" width="150"/>
      <el-table-column label="交期" prop="item.schedule.deliveryDate" width="100" align="center" :formatter="formatScheduleDeliveryDate"/>
      <el-table-column label="计划数量" width="120" v-slot="{row}" align="right">
        <span v-if="row.item.schedule?.scheduleQty != null">
          {{ utils.formatter.number(row.item.schedule.scheduleQty, {digits: 2}) }}{{ row.item.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.item.material.baseUnit) : '' }}
        </span>
        <span v-else-if="row.item.receiveQty != null">
          {{ utils.formatter.number(row.item.receiveQty, {digits: 2}) }}{{ row.item.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.item.material.baseUnit) : '' }}
        </span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="收料数量" width="120" v-slot="{row}" align="right">
        <template v-if="row.isEditing && permissions.edit()">
          <div class="flex items-center justify-end gap-1">
            <inline-editor v-model="row.item.receiveQty" type="number" :precision="2" :is-editing="row.isEditing && permissions.edit()" @change="markChanged(row)"/>
            <span v-if="row.item.material?.baseUnit">{{ BizDictionary.MaterialUnit.findLabel(row.item.material.baseUnit) }}</span>
          </div>
        </template>
        <span v-else>
          <template v-if="row.item.receiveQty != null">
            {{ utils.formatter.number(row.item.receiveQty, {digits: 2}) }}{{ row.item.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.item.material.baseUnit) : '' }}
          </template>
          <template v-else>-</template>
        </span>
      </el-table-column>
      <el-table-column label="备注" prop="item.remark" min-width="200">
        <template v-slot="{row}">
          <inline-editor v-if="row.isEditing && permissions.edit()" v-model="row.item.remark" type="textarea" :is-editing="row.isEditing && permissions.edit()" @change="markChanged(row)"/>
          <span v-else>{{ row.item.remark || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right" align="center" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing || !permissions.edit()"/>
          <el-button type="danger" :icon="Delete" @click="handleDeleteItem(row.item)" :loading="loading.isLoading" :disabled="!permissions.delete(row.item)">删除</el-button>
        </el-button-group>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showScheduleSelector" title="选择物料采购计划" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4">
        <el-button type="primary" :icon="Refresh" @click="loadSchedulesForSelector" :loading="scheduleGrid.isLoading">刷新</el-button>
      </div>
      <el-table row-key="id" ref="scheduleTable" border  :data="scheduleGrid.rows" show-overflow-tooltip empty-text="暂无可选择的物料采购计划" @selection-change="(selection: MaterialScheduleDto[])=>scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="ID" prop="id" width="80" />
        <el-table-column label="订单编号" prop="bulkOrder.no" width="120" v-slot="{row}">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
        </el-table-column>
        <el-table-column label="客户订单号" width="150" v-slot="{row}">
          {{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
        </el-table-column>
        <el-table-column label="款号" prop="bulkOrder.styleNo" width="100"/>
        <el-table-column label="订单交期" prop="bulkOrder.deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
        <el-table-column label="物料" prop="material.name" width="150"/>
        <el-table-column label="物料颜色" prop="materialColor" width="100"/>
        <el-table-column label="物料规格" prop="materialSize" width="100"/>
        <el-table-column label="供应商" prop="supplier.shortName" width="150"/>
        <el-table-column label="交期" prop="deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
        <el-table-column label="计划数量" width="120" v-slot="{row}" align="right">
          <span v-if="row.scheduleQty != null">
            {{ utils.formatter.number(row.scheduleQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
          </span>
          <span v-else>-</span>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ scheduleGrid.selection.length }} 个物料采购计划</span>
          <div class="flex gap-2">
            <el-button @click="showScheduleSelector = false">取消</el-button>
            <el-button type="primary" @click="handleConfirmScheduleSelect" :disabled="scheduleGrid.selection.length === 0">确定 ({{ scheduleGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, ref, useTemplateRef, watch} from "vue";
import {Back, Check, Delete, Edit, List, Plan, Refresh} from "@icon-park/vue-next";
import type FactoryMaterialReceiptDto from "@/application/model/dto/FactoryMaterialReceiptDto.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type FactoryMaterialReceiptItemDto from "@/application/model/dto/FactoryMaterialReceiptItemDto.ts";
import factoryMaterialReceiptApi from "@/application/api/factoryMaterialReceiptApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import {get} from "@vueuse/core";
import utils from "@/framework/util/Utils.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import InlineEditor from "@/application/view/common/InlineEditor.vue";
import {SystemFormats} from "@/application/common/const.ts";
import FactoryMaterialReceiptStatus from "@/application/model/enums/FactoryMaterialReceiptStatus.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  items: FactoryMaterialReceiptItemDto[];
  receiptId?: number;
  receipt?: FactoryMaterialReceiptDto;
}>()

const permissions = {
  add() {
    return (props.receipt?.status === FactoryMaterialReceiptStatus.DRAFT.name || props.receipt?.status === FactoryMaterialReceiptStatus.REVOKED.name) && !!props.receiptId;
  },
  edit() {
    return props.receipt?.status === FactoryMaterialReceiptStatus.DRAFT.name || props.receipt?.status === FactoryMaterialReceiptStatus.REVOKED.name;
  },
  delete(item: FactoryMaterialReceiptItemDto) {
    return (props.receipt?.status === FactoryMaterialReceiptStatus.DRAFT.name || props.receipt?.status === FactoryMaterialReceiptStatus.REVOKED.name) && !!item.id;
  }
}

const canAdd = computed(() => {
  return permissions.add();
});

const {
  markChanged,
  restore,
  getChangedItems,
  merge,
  initial,
  editableItems,
  isAnyChange,
  startEditAll,
  startEdit,
  isAnyEditing
} = useArrayEditor<FactoryMaterialReceiptItemDto>(props.items || [])

watch(() => props.items, (newItems) => {
  initial(newItems || [])
}, {deep: true})

const formatOrderDeliveryDate = (row: EditableItem<FactoryMaterialReceiptItemDto>, column: any, cellValue: any) => {
  const date = row.item.bulkOrder?.deliveryDate
  if (!date) {
    return '-'
  }
  return utils.formatter.date(date, SystemFormats.date)
}

const formatScheduleDeliveryDate = (row: EditableItem<FactoryMaterialReceiptItemDto>, column: any, cellValue: any) => {
  const date = row.item.schedule?.deliveryDate
  if (!date) {
    return '-'
  }
  return utils.formatter.date(date, SystemFormats.date)
}

const handleRowDblClick = (row: EditableItem<FactoryMaterialReceiptItemDto>) => {
  if (permissions.edit() && !row.isEditing) {
    startEdit(row)
  }
}

const handleSaveItems = async () => {
  if (!permissions.edit()) {
    Notifier.messageWarning('收料单已生效，不允许修改')
    return
  }
  if (!props.receiptId) {
    Notifier.messageWarning('请先保存收料单')
    return
  }
  const {changed} = getChangedItems()
  if (changed.length === 0) {
    Notifier.messageWarning('没有需要保存的修改')
    return
  }
  try {
    loading.startLoading()
    const saved = await factoryMaterialReceiptApi.updateItems(props.receiptId, changed)
    merge()
    Notifier.messageSuccess('保存成功')
    emits('saved')
  } catch (error) {
    console.error('保存失败:', error)
    Notifier.messageError('保存失败')
  } finally {
    loading.finishLoading()
  }
}

const handleCancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您有未保存的修改，确认要取消吗？')
  }
  restore()
}

const emits = defineEmits(['saved'])

const loading = useLoading()
const showScheduleSelector = ref(false)
const scheduleGrid = useDataGrid<MaterialScheduleDto>()
const scheduleTable = useTemplateRef<{toggleRowSelection: (row: MaterialScheduleDto) => void}>('scheduleTable')

const handleAddSchedule = () => {
  if (!permissions.add()) {
    Notifier.messageWarning('收料单已生效，不允许添加物料采购计划')
    return
  }
  if (!props.receiptId) {
    Notifier.messageWarning('请先保存收料单')
    return
  }
  showScheduleSelector.value = true
}

const loadSchedulesForSelector = async () => {
  if (!props.receiptId) {
    Notifier.messageWarning('请先保存收料单')
    return
  }
  try {
    scheduleGrid.startLoading()
    const rows = await factoryMaterialReceiptApi.queryAvailableSchedules(props.receiptId)
    const existingScheduleIds = new Set(
      (props.items || [])
        .map((item: FactoryMaterialReceiptItemDto) => item.scheduleId)
        .filter((id: number | undefined): id is number => id != null)
    )
    const filteredRows = (rows || []).filter(schedule => {
      return schedule.id == null || !existingScheduleIds.has(schedule.id)
    })
    scheduleGrid.updateRows(filteredRows)
  } catch (error) {
    console.error('加载物料采购计划失败:', error)
    Notifier.messageError('加载物料采购计划失败')
  } finally {
    scheduleGrid.finishLoading()
  }
}

const handleScheduleRowClick = (row: MaterialScheduleDto) => {
  get(scheduleTable)?.toggleRowSelection(row)
}

const handleConfirmScheduleSelect = async () => {
  const selectedSchedules = scheduleGrid.selection
  if (selectedSchedules.length === 0) {
    Notifier.messageWarning('请选择要添加的物料采购计划')
    return
  }

  if (!props.receiptId) {
    Notifier.messageWarning('请先保存收料单')
    return
  }

  try {
    loading.startLoading()
    const scheduleIds = selectedSchedules.map(schedule => schedule.id!).filter(id => id != null)
    await factoryMaterialReceiptApi.addItemsFromSchedules(props.receiptId, scheduleIds)
    Notifier.messageSuccess('添加成功')
    showScheduleSelector.value = false
    emits('saved')
  }  finally {
    loading.finishLoading()
  }
}

const handleDeleteItem = async (row: FactoryMaterialReceiptItemDto) => {
  if (!permissions.delete(row)) {
    Notifier.messageWarning('收料单已生效，不允许删除收料单条目')
    return
  }
  if (!row.id || !props.receiptId) {
    return
  }
  await Notifier.messageConfirm('确认删除该收料单条目吗？')
  try {
    loading.startLoading()
    await factoryMaterialReceiptApi.removeItem(props.receiptId, row.id)
    Notifier.messageSuccess('删除成功')
    emits('saved')
  }  finally {
    loading.finishLoading()
  }
}

watch(() => showScheduleSelector.value, (show) => {
  if (show) {
    loadSchedulesForSelector()
  } else {
    scheduleGrid.clear()
  }
})
</script>
