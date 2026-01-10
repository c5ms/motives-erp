<template>
  <app-panel :icon="List">
    <template #title>
      <span>排产项目</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="handleSaveItems" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && permissions.edit()">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="handleCancelEdit" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddSchedule()" :disabled="!permissions.add()">添加排产</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无合同项目" native-scrollbar row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="排产ID" prop="item.scheduleId" width="100" align="right"/>
      <el-table-column label="订单编号" prop="item.bulkOrder.no" width="120" v-slot="{row}">
        <bulk-order-link v-if="row.item.bulkOrder?.no" :no="row.item.bulkOrder.no"/>
      </el-table-column>
      <el-table-column label="客户订单号" width="150" v-slot="{row}">
        {{ row.item.bulkOrder?.customerOrderNo }}{{ row.item.bulkOrder?.customerOrderItemNo ? '-' + row.item.bulkOrder.customerOrderItemNo : '' }}
      </el-table-column>
      <el-table-column label="款号" prop="item.bulkOrder.styleNo" width="100"/>
      <el-table-column label="订单交期" prop="item.bulkOrder.deliveryDate" width="100" align="center" :formatter="formatOrderDeliveryDate"/>
      <el-table-column label="订单数量" prop="item.bulkOrder.totalQuantity" width="100" align="right" :formatter="appGridFormatter.number(0)"/>
      <el-table-column label="工厂交期" prop="item.schedule.deliveryDate" width="100" align="center" :formatter="formatScheduleDeliveryDate"/>
      <el-table-column label="排产单价" width="80" align="right" v-slot="{row}">
        <span class="text-orange-600">{{ row.item.schedule.unitPrice ? utils.formatter.number(row.item.schedule.unitPrice, row.item.schedule.currency) : '待定' }}</span>
      </el-table-column>
      <el-table-column label="合同单价" width="80" v-slot="{row}" align="right">
        <inline-editor v-if="row.isEditing && permissions.edit()" v-model="row.item.unitPrice" type="number" :precision="2" :is-editing="row.isEditing && permissions.edit()" @change="handleUnitPriceChange(row)"/>
        <span v-else-if="row.item.unitPrice != null && props.paymentCurrency">{{ utils.formatter.money(row.item.unitPrice, {currency: props.paymentCurrency}) }}</span>
        <span v-else-if="row.item.unitPrice != null">{{ utils.formatter.number(row.item.unitPrice, {digits: 2}) }}</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="加工数量" prop="item.quantity" width="100" align="right" :formatter="appGridFormatter.number(0)"/>
      <el-table-column label="加工费总金额" width="120" v-slot="{row}" align="right">
        <span v-if="row.item.totalAmount != null && props.paymentCurrency">{{ utils.formatter.money(row.item.totalAmount, {currency: props.paymentCurrency}) }}</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="附加费用" width="120" align="right" v-slot="{row}">
        <div class="flex items-center justify-end gap-2">
          <span>{{ getExtraAmount(row.item) != null ? utils.formatter.money(getExtraAmount(row.item)!, {currency: props.paymentCurrency}) : '-' }}</span>
          <el-button type="primary" :icon="List" @click="handleShowFeesWindow(row)"/>
        </div>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right" align="center" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing || !permissions.edit()"/>
          <el-button type="danger" :icon="Delete" @click="handleDeleteItem(row.item)" :loading="loading.isLoading" :disabled="!permissions.delete(row.item)">删除</el-button>
        </el-button-group>
      </el-table-column>
    </el-table>
    <div class="mt-2 text-right bg-white p-2">
      <div class="text-red-600 font-bold text-lg">
        <span>总数量：{{ utils.formatter.number(totalQuantity) }}</span>
        <template v-if="amountByCurrency.length === 1">
          <span class="ml-4">总金额：{{ formattedTotalAmount }}</span>
        </template>
        <template v-else>
          <span class="ml-4">总金额：</span>
          <span v-for="(amount, index) in amountByCurrency" :key="index" class="ml-2">
            {{ amount.formatted }}<span v-if="index < amountByCurrency.length - 1">，</span>
          </span>
        </template>
      </div>
    </div>

    <el-dialog v-model="showFeesWindow.visible"
               :title="`附加费用管理 - ${showFeesWindow.item?.bulkOrder?.no || ''}`"
               width="800px">
        <production-contract-item-fees
          v-if="showFeesWindow.item?.id && contract"
          :contract="contract"
          :contract-item-id="showFeesWindow.item.id"
          @saved="handleFeesWindowSaved"/>
    </el-dialog>

    <el-dialog v-model="showScheduleSelector" title="选择排产" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4">
        <el-button type="primary" :icon="Refresh" @click="loadSchedulesForSelector" :loading="scheduleGrid.isLoading">刷新</el-button>
      </div>
      <el-table row-key="id" ref="scheduleTable" border native-scrollbar :data="scheduleGrid.rows" show-overflow-tooltip empty-text="暂无可选择的排产" @selection-change="(selection: ProductionScheduleDto[])=>scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="ID" prop="id" width="80" />
        <el-table-column label="订单编号" prop="bulkOrder.no" width="120" v-slot="{row}">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
        </el-table-column>
        <el-table-column label="客户订单号" width="150" v-slot="{row}">
          {{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
        </el-table-column>
        <el-table-column label="款号" prop="bulkOrder.styleNo" width="100"/>
        <el-table-column label="数量" prop="quantity" width="100" align="right"/>
        <el-table-column label="交期" prop="deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
        <el-table-column label="单价" prop="unitPrice" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
        <el-table-column label="总金额" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ scheduleGrid.selection.length }} 个排产</span>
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
import type ProductionContractDto from "@/application/model/dto/ProductionContractDto.ts";
import {useArrayEditor, EditableItem} from "@/framework/util/useArrayEditor.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type ProductionContractItemDto from "@/application/model/dto/ProductionContractItemDto.ts";
import productionContractApi from "@/application/api/productionContractApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import {get} from "@vueuse/core";
import {SystemFormats} from "@/application/common/const.ts";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import utils from "@/framework/util/Utils.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import InlineEditor from "@/application/view/common/InlineEditor.vue";
import ProductionContractItemFees from "@/application/view/domain/production/ProductionContractItemFees.vue";

const props = defineProps<{
  items: ProductionContractItemDto[];
  contractId?: number;
  contractStatus?: string;
  paymentCurrency?: string;
  contract?: ProductionContractDto;
}>()

const permissions = {
  add() {
    return props.contractStatus === ProductionContractStatus.DRAFT.name || props.contractStatus === ProductionContractStatus.REVOKED.name;
  },
  edit() {
    return props.contractStatus === ProductionContractStatus.DRAFT.name || props.contractStatus === ProductionContractStatus.REVOKED.name;
  },
  delete(item: ProductionContractItemDto) {
    return (props.contractStatus === ProductionContractStatus.DRAFT.name || props.contractStatus === ProductionContractStatus.REVOKED.name) && !!item.id;
  }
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
} = useArrayEditor<ProductionContractItemDto>(props.items || [])

watch(() => props.items, (newItems) => {
  initial(newItems || [])
}, {deep: true})

const handleUnitPriceChange = (row: EditableItem<ProductionContractItemDto>) => {
  const unitPrice = row.item.unitPrice || 0
  const quantity = row.item.quantity || 0
  row.item.totalAmount = Math.round(unitPrice * quantity * 100) / 100
  markChanged(row)
}

const handleRowDblClick = (row: EditableItem<ProductionContractItemDto>) => {
  if (permissions.edit() && !row.isEditing) {
    startEdit(row)
  }
}

const formatOrderDeliveryDate = (row: EditableItem<ProductionContractItemDto>, column: any, cellValue: any) => {
  const date = row.item.bulkOrder?.deliveryDate
  if (!date) {
    return '-'
  }
  return utils.formatter.date(date, SystemFormats.date)
}

const formatScheduleDeliveryDate = (row: EditableItem<ProductionContractItemDto>, column: any, cellValue: any) => {
  const date = row.item.schedule?.deliveryDate
  if (!date) {
    return '-'
  }
  return utils.formatter.date(date, SystemFormats.date)
}

const handleSaveItems = async () => {
  if (!permissions.edit()) {
    Notifier.messageWarning('合同已生效，不允许修改')
    return
  }
  if (!props.contractId) {
    Notifier.messageWarning('请先保存合同')
    return
  }
  const {changed} = getChangedItems()
  if (changed.length === 0) {
    Notifier.messageWarning('没有需要保存的修改')
    return
  }
  try {
    loading.startLoading()
    const saved = await productionContractApi.updateItems(props.contractId, changed)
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

const totalQuantity = computed(() => {
  if (!editableItems || editableItems.length === 0) {
    return 0
  }
  return editableItems
    .filter((item: EditableItem<ProductionContractItemDto>) => !item.isDeleted)
    .reduce((sum: number, editableItem: EditableItem<ProductionContractItemDto>) => sum + (editableItem.item.quantity || 0), 0)
})

const amountByCurrency = computed(() => {
  const paymentCurrency = props.paymentCurrency || 'CNY'
  
  if (!editableItems || editableItems.length === 0) {
    return []
  }
  
  let totalAmount = 0
  for (const editableItem of editableItems) {
    if (editableItem.isDeleted) {
      continue
    }
    const item = editableItem.item
    const itemAmount = item.totalAmount || 0
    const extraAmount = getExtraAmount(item) || 0
    totalAmount += (itemAmount + extraAmount)
  }
  
  return [{
    currency: paymentCurrency,
    amount: totalAmount,
    formatted: utils.formatter.money(totalAmount, {currency: paymentCurrency, digits: 2})
  }]
})

const formattedTotalAmount = computed(() => {
  const paymentCurrency = props.paymentCurrency || 'CNY'
  if (amountByCurrency.value.length === 0) {
    return utils.formatter.money(0, {currency: paymentCurrency, digits: 2})
  }
  return amountByCurrency.value[0].formatted
})

const emits = defineEmits(['saved'])

const loading = useLoading()
const showScheduleSelector = ref(false)
const scheduleGrid = useDataGrid<ProductionScheduleDto>()
const scheduleTable = useTemplateRef<{toggleRowSelection: (row: ProductionScheduleDto) => void}>('scheduleTable')
const showFeesWindow = ref<{visible: boolean; item?: ProductionContractItemDto}>({visible: false})

const handleAddSchedule = () => {
  if (!permissions.add()) {
    Notifier.messageWarning('合同已生效，不允许添加排产')
    return
  }
  if (!props.contractId) {
    Notifier.messageWarning('请先保存合同')
    return
  }
  showScheduleSelector.value = true
}

const loadSchedulesForSelector = async () => {
  if (!props.contractId) {
    Notifier.messageWarning('请先保存合同')
    return
  }
  try {
    scheduleGrid.startLoading()
    const rows = await productionContractApi.queryAvailableSchedules(props.contractId)
    scheduleGrid.updateRows(rows || [])
  } catch (error) {
    console.error('加载排产失败:', error)
    Notifier.messageError('加载排产失败')
  } finally {
    scheduleGrid.finishLoading()
  }
}

const handleScheduleRowClick = (row: ProductionScheduleDto) => {
  get(scheduleTable)?.toggleRowSelection(row)
}

const handleConfirmScheduleSelect = async () => {
  const selectedSchedules = scheduleGrid.selection
  if (selectedSchedules.length === 0) {
    Notifier.messageWarning('请选择要添加的排产')
    return
  }

  if (!props.contractId) {
    Notifier.messageWarning('请先保存合同')
    return
  }

  try {
    loading.startLoading()
    const scheduleIds = selectedSchedules.map(schedule => schedule.id!).filter(id => id != null)
    await productionContractApi.addItemsFromSchedules(props.contractId, scheduleIds)
    Notifier.messageSuccess('添加成功')
    showScheduleSelector.value = false
    emits('saved')
  }  finally {
    loading.finishLoading()
  }
}

const handleDeleteItem = async (row: ProductionContractItemDto) => {
  if (!permissions.delete(row)) {
    Notifier.messageWarning('合同已生效，不允许删除合同项')
    return
  }
  if (!row.id || !props.contractId) {
    return
  }
  await Notifier.messageConfirm('确认删除该合同项吗？')
  try {
    loading.startLoading()
    await productionContractApi.removeItem(props.contractId, row.id)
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

const getExtraAmount = (item: ProductionContractItemDto): number | null => {
  if (item.extraAmount != null) {
    return item.extraAmount
  }
  if (!item.fees || item.fees.length === 0) {
    return null
  }
  return item.fees.reduce((sum, fee) => sum + (fee.amount || 0), 0)
}

const handleShowFeesWindow = (row: EditableItem<ProductionContractItemDto>) => {
  showFeesWindow.value = {
    visible: true,
    item: row.item
  }
}

const handleFeesWindowSaved = () => {
  emits('saved')
}
</script>
