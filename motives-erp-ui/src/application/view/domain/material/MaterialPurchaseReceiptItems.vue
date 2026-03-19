<template>
  <app-panel :icon="List">
    <template #title>
      <span>收料单条目</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="handleSaveItems" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && permissions.edit()">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="handleCancelEdit" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Calendar" @click="handleAddSchedule()" :disabled="!permissions.add()">添加采购条目</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无收料单条目" row-key="id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column align="center" label="ID" prop="item.id" width="80"/>
      <el-table-column label="业务" prop="bulkOrder.no" width="250" v-slot="{row}">
        <bulk-order-cell v-if="row.item.bulkOrder" :bulk-order="row.item.bulkOrder" show-biz-type border/>
        <material-purchase-order-cell v-else-if="row.item.purchaseOrder" :order="row.item.purchaseOrder" border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料" min-width="300">
        <material-cell v-if="row.item.material" :material="row.item.material" :columns="2" show-main border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="供应商" min-width="150">
        <supplier-cell v-if="row.item.supplier" :supplier="row.item.supplier" border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="收料工厂" min-width="150">
        <factory-cell :factory="row.item.receiveFactory" :selectable="row.isEditing && permissions.edit()" border @select="(f) => handleReceiveFactorySelect(row, f)"/>
      </el-table-column>
      <el-table-column label="收料情况" v-slot="{row}" width="500">
        <div class="rich-cell-box">
          <progress-line :total="toNum(row.item.purchaseSchedule?.purchaseQuantity)" :value="getProgressValue(row.item)" warning-if-overflow/>
          <div class="mt-0.5 p-0.5 px-1  flex justify-between  rounded bg-blue-100">
            <div class="flex items-center space-x-1">
              <span class="text-gray-500">入库</span>
              <template v-if="row.isEditing && permissions.edit()">
                <div class="flex items-center justify-end gap-1">
                  <span class="w-20">
                    <rich-cell-editor v-model="row.item.receiveQty" type="number" :precision="2" :is-editing="row.isEditing && permissions.edit()" @change="markChanged(row)"/>
                  </span>
                  <span v-if="row.item.material?.purchaseUnit">{{ unitLabel(row.item.material.purchaseUnit) }}</span>
                </div>
              </template>
              <template v-else>
                <span class="text-orange-600 font-semibold">{{ utils.formatter.number(toNum(row.item.receiveQty), {digits: 2}) }}{{ row.item.material?.purchaseUnit ? ' ' + unitLabel(row.item.material.purchaseUnit) : '' }}</span>
              </template>
            </div>
            <div class="flex items-center space-x-1">
              <span class="text-gray-500">记账</span>
              <template v-if="row.isEditing && permissions.edit()">
                <div class="flex items-center justify-end gap-1">
                  <span class="w-20">
                    <rich-cell-editor v-model="row.item.bookQty" type="number" :precision="2" :is-editing="row.isEditing && permissions.edit()" @change="markChanged(row)"/>
                  </span>
                  <span v-if="row.item.material?.purchaseUnit">{{ unitLabel(row.item.material.purchaseUnit) }}</span>
                </div>
              </template>
              <template v-else>
                <span class="text-orange-600 font-semibold">{{ utils.formatter.number(toNum(row.item.bookQty), {digits: 2}) }}{{ row.item.material?.purchaseUnit ? ' ' + unitLabel(row.item.material.purchaseUnit) : '' }}</span>
              </template>
            </div>
            <div class="flex items-center space-x-1">
              <span class="text-gray-500">退料</span>
              <span class=" "> {{ utils.formatter.number(toNum(row.item?.returnedQty), {digits: 2}) }}{{ row.item.material?.purchaseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.item.material.purchaseUnit) : '' }}</span>
            </div>
            <div class="flex items-center">
              <el-checkbox :disabled="!row.isEditing || !permissions.edit()" v-model="row.item.isFinal" @change="markChanged(row)">完成</el-checkbox>
            </div>
          </div>
        </div>
      </el-table-column>
      <el-table-column label="备注" prop="item.remark" min-width="200">
        <template v-slot="{row}">
          <div class="h-16">
            <rich-cell-editor type="textarea" v-model="row.item.remark" :is-editing="row.isEditing && permissions.edit()" @change="markChanged(row)"/>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right" align="center" v-slot="{row}">
        <el-button-group direction="vertical">
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing || !permissions.edit()">编辑</el-button>
          <el-button type="danger" :icon="Delete" @click="handleDeleteItem(row.item)" :loading="loading.isLoading" :disabled="!permissions.delete(row.item)">删除</el-button>
        </el-button-group>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showScheduleSelector" title="选择收料项目" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4 flex items-center gap-4">
        <el-button type="primary" :icon="Refresh" @click="loadSchedulesForSelector" :loading="scheduleGrid.isLoading">刷新</el-button>
      </div>
      <el-table row-key="id" ref="scheduleTable" border :data="scheduleGrid.rows" show-overflow-tooltip empty-text="暂无可选择的物料采购计划" @selection-change="(selection: MaterialPurchaseScheduleDto[])=>scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="业务" prop="bulkOrder.no" width="250" v-slot="{row}">
          <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border/>
          <material-purchase-order-cell v-if="row.purchaseOrder" :order="row.purchaseOrder as any" border/>
        </el-table-column>
        <el-table-column label="物料" min-width="260">
          <template #default="{row}">
            <material-cell v-if="row.material" :material="row.material" show-main border :columns="2"/>
          </template>
        </el-table-column>
        <el-table-column label="供应商" v-slot="{row}" min-width="150">
          <supplier-cell :supplier="row.supplier" border/>
        </el-table-column>
        <el-table-column label="收料工厂" width="120" v-slot="{row}">
          <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory" border/>
        </el-table-column>
        <el-table-column label="收料完成" width="90" align="center" v-slot="{row}">
          <el-tag v-if="row.isReceived" type="success" size="small">是</el-tag>
          <span v-else class="text-gray-400">否</span>
        </el-table-column>
        <el-table-column label="采购数量" prop="purchaseQuantity" width="80" align="right"/>
        <el-table-column label="已收数量" prop="receivedQty" width="80" align="right"/>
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
import {Back, Calendar, Check, Delete, Edit, List, Refresh} from "@element-plus/icons-vue";
import type {MaterialPurchaseReceiptDto} from "@/application/model/dto/MaterialPurchaseReceiptDto"
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {MaterialPurchaseReceiptItemDto} from "@/application/model/dto/MaterialPurchaseReceiptItemDto"
import type {FactoryDto} from "@/application/model/dto/FactoryDto"
import materialPurchaseReceiptApi from "@/application/api/materialPurchaseReceiptApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type {MaterialPurchaseScheduleDto} from "@/application/model/dto/MaterialPurchaseScheduleDto"
import {get} from "@vueuse/core";
import utils from "@/framework/util/Utils.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import MaterialPurchaseReceiptStatus from "@/application/model/enums/MaterialPurchaseReceiptStatus.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import MaterialPurchaseOrderCell from "@/application/view/support/cell/MaterialPurchaseOrderCell.vue";

const unitLabel = (code?: string | null) => {
  if (!code) {
    return ''
  }
  return BizDictionary.MaterialUnit.findLabel(code) || code
}

/** 统一转为数字，避免 API 返回 string 导致进度条计算错误（如 "10" + 5 = "105"） */
const toNum = (v: unknown): number => {
  if (v == null || v === '') return 0
  const n = Number(v)
  return Number.isFinite(n) ? n : 0
}

const props = defineProps<{
  items: MaterialPurchaseReceiptItemDto[];
  receiptId?: number;
  receipt?: MaterialPurchaseReceiptDto;
}>()


const permissions = {
  add() {
    return (props.receipt?.status === MaterialPurchaseReceiptStatus.DRAFT.name || props.receipt?.status === MaterialPurchaseReceiptStatus.CANCELED.name) && !!props.receiptId;
  },
  edit() {
    return props.receipt?.status === MaterialPurchaseReceiptStatus.DRAFT.name || props.receipt?.status === MaterialPurchaseReceiptStatus.CANCELED.name;
  },
  delete(item: MaterialPurchaseReceiptItemDto) {
    return (props.receipt?.status === MaterialPurchaseReceiptStatus.DRAFT.name || props.receipt?.status === MaterialPurchaseReceiptStatus.CANCELED.name) && !!item.id;
  }
}

const canAdd = computed(() => {
  return permissions.add();
});

const isReceiptEffective = () =>
  props.receipt?.status === MaterialPurchaseReceiptStatus.EFFECTIVE.name

/** 进度条当前值（采购单位）：已生效时=采购计划已收数量；草稿时=已收+本报单收料（避免提交后重复累计） */
const getProgressValue = (item: MaterialPurchaseReceiptItemDto) => {
  const received = toNum(item.purchaseSchedule?.receivedQty)
  if (isReceiptEffective()) {
    return received
  }
  return received + toNum(item.receiveQty)
}

/** 已收数量展示（采购单位） */
const getReceivedDisplay = (item: MaterialPurchaseReceiptItemDto) => {
  return item.purchaseSchedule?.receivedQty ?? 0
}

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
} = useArrayEditor<MaterialPurchaseReceiptItemDto>(props.items || [])

watch(() => props.items, (newItems) => {
  const rows = (newItems || []).map(i => {
    const scheduleQty = i?.purchaseSchedule?.purchaseQuantity
    if (scheduleQty != null && i.receiveQty == null) {
      i.receiveQty = scheduleQty
    }
    if (i.bookQty == null && i.receiveQty != null) {
      i.bookQty = i.receiveQty
    }
    return i
  })
  initial(rows)
}, {deep: true})

const handleRowDblClick = (row: EditableItem<MaterialPurchaseReceiptItemDto>) => {
  if (permissions.edit() && !row.isEditing) {
    startEdit(row)
  }
}

const handleReceiveFactorySelect = (row: EditableItem<MaterialPurchaseReceiptItemDto>, factory: FactoryDto | null) => {
  if (!factory?.id) {
    row.item.receiveFactoryId = undefined
    row.item.receiveFactory = undefined
  } else {
    row.item.receiveFactoryId = factory.id
    row.item.receiveFactory = {id: factory.id, shortName: factory.shortName, name: factory.name, code: factory.code}
  }
  markChanged(row)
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
    const saved = await materialPurchaseReceiptApi.updateItems(props.receiptId, changed)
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
const scheduleGrid = useDataGrid<MaterialPurchaseScheduleDto>()
const scheduleTable = useTemplateRef<{ toggleRowSelection: (row: MaterialPurchaseScheduleDto) => void }>('scheduleTable')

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
    const rows = await materialPurchaseReceiptApi.listAvailablePurchase(props.receiptId)
    const existingScheduleIds = new Set(
      (props.items || [])
        .map((item: MaterialPurchaseReceiptItemDto) => item.purchaseId)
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

const handleScheduleRowClick = (row: MaterialPurchaseScheduleDto) => {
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
    const purchaseIds = selectedSchedules.map(schedule => schedule.id!).filter(id => id != null)
    await materialPurchaseReceiptApi.addItemsFromPurchases(props.receiptId, purchaseIds)
    Notifier.messageSuccess('添加成功')
    showScheduleSelector.value = false
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const handleDeleteItem = async (row: MaterialPurchaseReceiptItemDto) => {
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
    await materialPurchaseReceiptApi.removeItem(props.receiptId, row.id)
    Notifier.messageSuccess('删除成功')
    emits('saved')
  } finally {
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
