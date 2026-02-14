<template>
  <app-panel :icon="List">
    <template #title>
      <span>收料单条目</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="handleSaveItems" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && permissions.edit()">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="handleCancelEdit" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddSchedule()" :disabled="!permissions.add()">添加采购条目</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无收料单条目" row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column align="center" label="ID" prop="item.id" width="80"/>
      <el-table-column v-slot="{row}" label="业务" min-width="260">
        <bulk-order-cell v-if="row.item.bulkOrder" :bulk-order="row.item.bulkOrder" show-biz-type border/>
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
      <el-table-column label="收料情况" v-slot="{row}" width="450">
        <div class="rich-cell-box">
          <div class="flex items-center  justify-between">
            <progress-line :total="row.item.purchase.scheduleQty || 0" :value="getProgressValue(row.item)" warning-if-overflow/>
          </div>
          <div class="pt-1 flex justify-between space-x-4 ">
            <div class="flex items-center  space-x-1">
              <span class="text-gray-500">采购</span>
              <span class=" text-gray-800 "> {{ utils.formatter.number(row.item.purchase.scheduleQty, {digits: 2}) || '' }} {{ BizDictionary.MaterialUnit.findLabel(row.item.material.purchaseUnit) }} </span>
            </div>
            <div class="flex items-center  space-x-1">
              <span class="text-gray-500">共收</span>
              <span class=" text-orange-600"> {{ utils.formatter.number(row.item.purchase?.receivedQty, {digits: 2}) }}{{ BizDictionary.MaterialUnit.findLabel(row.item.material.purchaseUnit) }}</span>
            </div>

            <div class="flex items-center  space-x-1">
              <span class="text-gray-500">共退</span>
              <span class=" text-orange-600"> {{ utils.formatter.number(row.item.purchase?.returnedQty, {digits: 2}) }}{{ BizDictionary.MaterialUnit.findLabel(row.item.material.purchaseUnit) }}</span>
            </div>
            <div class="flex items-center space-x-1">
              <span class="text-gray-500">本次</span>
              <template v-if="row.isEditing && permissions.edit()">
                <div class="flex items-center justify-end gap-1">
                  <span class="w-20">
                    <rich-cell-editor v-model="row.item.receiveQty" type="number" :precision="2" :is-editing="row.isEditing && permissions.edit()" @change="markChanged(row)"/>
                  </span>
                  <span v-if="row.item.material?.baseUnit">{{ unitLabel(row.item.material.purchaseUnit) }}</span>
                </div>
              </template>
              <span v-else class="text-orange-600 font-semibold">
                <template v-if="row.item.receiveQty != null">
                  {{ utils.formatter.number(row.item.receiveQty, {digits: 2}) }}{{ row.item.material?.purchaseUnit ? ' ' + unitLabel(row.item.material.purchaseUnit) : '' }}
                </template>
                <template v-else>-</template>
              </span>
            </div>
            <div class="flex items-center ">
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
      <el-table-column label="操作" width="160" fixed="right" align="center" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing || !permissions.edit()"/>
          <el-button type="danger" :icon="Delete" @click="handleDeleteItem(row.item)" :loading="loading.isLoading" :disabled="!permissions.delete(row.item)">删除</el-button>
        </el-button-group>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showScheduleSelector" title="选择物料采购" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4 flex items-center gap-4">
        <el-button type="primary" :icon="Refresh" @click="loadSchedulesForSelector" :loading="scheduleGrid.isLoading">刷新</el-button>
      </div>
      <el-table row-key="id" ref="scheduleTable" border :data="scheduleGrid.rows" show-overflow-tooltip empty-text="暂无可选择的物料采购计划" @selection-change="(selection: MaterialPurchaseDto[])=>scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="订单编号" prop="bulkOrder.no" width="250" v-slot="{row}">
          <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border/>
        </el-table-column>
        <el-table-column label="物料" min-width="260">
          <template #default="{row}">
            <material-cell v-if="row.material" :material="row.material" show-main border :columns="2"/>
          </template>
        </el-table-column>
        <el-table-column label="供应商" prop="supplier.shortName" width="150"/>
        <el-table-column label="收料工厂" width="120" v-slot="{row}">
          <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory" border/>
        </el-table-column>
        <el-table-column label="收料完成" width="90" align="center" v-slot="{row}">
          <el-tag v-if="row.isReceived" type="success" size="small">是</el-tag>
          <span v-else class="text-gray-400">否</span>
        </el-table-column>
        <el-table-column label="采购数量" prop="scheduleQty" width="80" align="right"/>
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
import {Back, Check, Delete, Edit, List, Plan, Refresh} from "@icon-park/vue-next";
import type MaterialPurchaseReceiptDto from "@/application/model/dto/MaterialPurchaseReceiptDto.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import type MaterialPurchaseReceiptItemDto from "@/application/model/dto/MaterialPurchaseReceiptItemDto.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto.ts";
import materialPurchaseReceiptApi from "@/application/api/materialPurchaseReceiptApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type MaterialPurchaseDto from "@/application/model/dto/MaterialPurchaseDto.ts";
import {get} from "@vueuse/core";
import utils from "@/framework/util/Utils.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import MaterialPurchaseReceiptStatus from "@/application/model/enums/MaterialPurchaseReceiptStatus.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import XEUtils from "xe-utils/ctor";
import ProgressLine from "@/application/view/common/ProgressLine.vue";

const unitLabel = (code?: string | null) => {
  if (!code) {
    return ''
  }
  return BizDictionary.MaterialUnit.findLabel(code) || code
}

const isReceiptEffective = () => props.receipt?.status === MaterialPurchaseReceiptStatus.EFFECTIVE.name

const toPurchaseUnit = (baseQty: number, item: MaterialPurchaseReceiptItemDto) => {
  const rate = item.material?.conversionRate
  if (!rate || rate <= 0) return 0
  return baseQty / rate
}

const getProgressValue = (item: MaterialPurchaseReceiptItemDto) => {
  const received = item.purchase?.receivedQty ?? 0
  const rate = item.material?.conversionRate
  if (!rate || rate <= 0) return received
  if (isReceiptEffective()) {
    return toPurchaseUnit(received, item)
  }
  return toPurchaseUnit(received + (item.receiveQty ?? 0), item)
}

const getReceivedDisplay = (item: MaterialPurchaseReceiptItemDto) => {
  const received = item.purchase?.receivedQty ?? 0
  return toPurchaseUnit(received, item)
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
    const scheduleQty = i?.purchase?.scheduleQty
    const rate = i?.material?.conversionRate
    if (scheduleQty != null && rate != null && XEUtils.isNumber(rate) && rate > 0) {
      const expected = scheduleQty * rate
      if (i.receiveQty == null || Math.abs(i.receiveQty - scheduleQty) < 1e-9) {
        i.receiveQty = expected
      }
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
const scheduleGrid = useDataGrid<MaterialPurchaseDto>()
const scheduleTable = useTemplateRef<{ toggleRowSelection: (row: MaterialPurchaseDto) => void }>('scheduleTable')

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

const handleScheduleRowClick = (row: MaterialPurchaseDto) => {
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
