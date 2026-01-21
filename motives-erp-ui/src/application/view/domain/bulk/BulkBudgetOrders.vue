<template>
  <app-panel :icon="List" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>相关订单</span>
      （<span>{{ editableItems.length }}个</span>）
    </template>
    <template #buttons>
      <el-button-group>
        <el-button v-if="isAnyEditing" :icon="Save" :loading="loading.isLoading" type="primary" @click="saveAll()">保存预算</el-button>
        <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消编辑</el-button>
      </el-button-group>
      <el-button :disabled="!BulkBudgetService.canEdit(props.budget)" :icon="Plus" type="primary" @click="showOrderSelector = true">添加订单</el-button>
      <el-button :icon="Refresh" type="primary" @click="loadItems()">刷新</el-button>
    </template>

    <el-table :data="editableItems" border empty-text="暂无相关订单" row-key="id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="ID" prop="item.id" width="60"/>
      <el-table-column v-slot="{row}" label="订单编号" prop="item.bulkOrder.no" width="120">
        <bulk-order-link v-if="row.item.bulkOrder?.no" :no="row.item.bulkOrder.no"/>
        <span v-else class="text-gray-400">待生成</span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="客户订单号" prop="item.bulkOrder.customerOrderNo" width="120">
        <span>{{ row.item.bulkOrder?.customerOrderNo + '' + (row.item.bulkOrder?.customerOrderItemNo ? '-' + row.item.bulkOrder.customerOrderItemNo : '') }} </span>
      </el-table-column>
      <el-table-column label="款号" prop="item.bulkOrder.styleNo" width="100"/>
      <el-table-column label="品名" prop="item.bulkOrder.productName" width="100"/>
      <el-table-column label="主面料" prop="item.bulkOrder.mainFabric" width="150"/>
      <el-table-column :formatter="appGridFormatter.number()" align="right" label="件数" prop="item.bulkOrder.totalQuantity" width="60"/>
      <el-table-column v-slot="{row}" align="right" label="单价" prop="item.unitPrice" width="80">
        <span v-if="row.item.unitPrice">{{ Utils.formatter.money(row.item.unitPrice, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.array()" label="颜色" prop="item.bulkOrder.colors"/>
      <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="来单日期" prop="item.bulkOrder.orderDate" width="100"/>
      <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="大货交期" prop="item.bulkOrder.deliveryDate" width="100"/>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.BulkOrderBudgetStatus)" align="center" label="预算状态" prop="item.bulkOrder.budgetStatus" width="80"/>
      <el-table-column label="预算" align="center">
        <template #header>
          <span>预算明细</span>
        </template>
        <el-table-column label="面料成本" prop="item.fabricFee" width="80" v-slot="{row}" align="right">
          <span v-if="row.item.fabricFee != null">{{ Utils.formatter.money(row.item.fabricFee, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
        </el-table-column>
        <el-table-column label="辅料成本" prop="item.accessoryFee" width="80" v-slot="{row}" align="right">
          <span v-if="row.item.accessoryFee != null">{{ Utils.formatter.money(row.item.accessoryFee, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
        </el-table-column>
        <el-table-column label="加工成本" prop="item.processingFee" width="80" v-slot="{row}" align="right">
          <rich-cell-editor v-model="row.item.processingFee" type="number" :precision="2" :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)" @change="() => markChanged(row)"  v-slot:display>
            <span v-if="row.item.processingFee">{{ Utils.formatter.money(row.item.processingFee, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
          </rich-cell-editor>
        </el-table-column>
        <el-table-column label="运输成本" prop="item.shippingFee" width="80" v-slot="{row}" align="right">
          <rich-cell-editor v-model="row.item.shippingFee" type="number" :precision="2"   :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)" @change="() => markChanged(row)" v-slot:display>
            <div v-if="row.item.shippingFee">{{ Utils.formatter.money(row.item.shippingFee, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</div>
          </rich-cell-editor>
        </el-table-column>
        <el-table-column label="管理费" prop="item.managementFee" width="80" v-slot="{row}" align="right">
          <rich-cell-editor v-model="row.item.managementFee" type="number" :precision="2" :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)" @change="() => markChanged(row)"   v-slot:display>
            <span  v-if="row.item.managementFee">{{ Utils.formatter.money(row.item.managementFee, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
          </rich-cell-editor>
        </el-table-column>
        <el-table-column label="其他费" prop="item.otherFee" width="80" v-slot="{row}" align="right">
          <rich-cell-editor v-model="row.item.otherFee" type="number" :precision="2" :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)" @change="() => markChanged(row)"   v-slot:display>
            <span v-if="row.item.otherFee">{{ Utils.formatter.money(row.item.otherFee, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
          </rich-cell-editor>
        </el-table-column>
        <el-table-column label="佣金" prop="item.commission" width="80" v-slot="{row}" align="right">
          <rich-cell-editor v-model="row.item.commission" type="number" :precision="2" :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)" @change="() => markChanged(row)"   v-slot:display>
            <span v-if="row.item.commission">{{ Utils.formatter.money(row.item.commission, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
          </rich-cell-editor>
        </el-table-column>
        <el-table-column label="税金" prop="item.tax" width="80" v-slot="{row}" align="right">
          <rich-cell-editor v-model="row.item.tax" type="number" :precision="2" :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)" @change="() => markChanged(row)"   v-slot:display>
            <span v-if="row.item.tax">{{ Utils.formatter.money(row.item.tax, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
          </rich-cell-editor>
        </el-table-column>
        <el-table-column label="FOB成本" prop="item.fobCost" width="80" v-slot="{row}" align="right">
          <span v-if="row.item.fobCost != null">{{ Utils.formatter.money(row.item.fobCost, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
        </el-table-column>
        <el-table-column label="总成本" prop="item.totalFee" width="80" v-slot="{row}" align="right">
          <span v-if="row.item.totalFee != null">{{ Utils.formatter.money(row.item.totalFee, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
        </el-table-column>
        <el-table-column label="单件利润" prop="item.unitProfit" width="80" v-slot="{row}" align="right">
          <span v-if="row.item.unitProfit != null">{{ Utils.formatter.money(row.item.unitProfit, {currency: SystemDefaults.BUDGET_CURRENCY}) }}</span>
        </el-table-column>
        <el-table-column label="GP(%)" prop="item.gp" width="80" v-slot="{row}" align="right">
          <span>{{ row.item.gp != null ? Utils.formatter.number(row.item.gp, {digits: 2}) + '%' : '-' }}</span>
        </el-table-column>
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" width="100">
        <template #default="{row}">
          <el-button :disabled="!BulkBudgetService.canEdit(props.budget)" :icon="Delete" type="danger" @click="handleUnbindOrder(row.item)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="showOrderSelector" :close-on-click-modal="false" :close-on-press-escape="false" title="选择订单" width="1200px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="orderGrid.isLoading" type="primary" @click="loadUnboundOrdersForSelector">刷新</el-button>
      </div>
      <el-table ref="bulkOrderTable" :data="orderGrid.rows" border
                empty-text="暂无可绑定的订单"
                row-key="id"
                show-overflow-tooltip
                @selection-change="(selection:BulkOrderDto[])=>orderGrid.select(selection)"
                @row-click="handleRowClick">
        <el-table-column align="center" type="selection" width="55"/>
        <el-table-column v-slot="{row}" label="订单编号" prop="no" width="140">
          <bulk-order-link v-if="row.no" :no="row.no"/>
        </el-table-column>
        <el-table-column v-slot="{row}" label="客户单号" width="120">
          <span>{{ row.customerOrderNo + '' + (row.customerOrderItemNo ? '-' + row.customerOrderItemNo : '') }} </span>
        </el-table-column>
        <el-table-column label="款号" prop="styleNo" width="100"/>
        <el-table-column label="品名" prop="productName" width="100"/>
        <el-table-column :formatter="appGridFormatter.array()" label="颜色" prop="colors" width="150"/>
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.BulkOrderStatus)" label="状态" prop="status" width="80"/>
        <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" label="交期" prop="deliveryDate" width="100"/>
        <el-table-column :formatter="appGridFormatter.number()" align="right" label="件数" prop="totalQuantity" width="60"/>
        <el-table-column v-slot="{row}" align="right" label="单价" prop="unitPrice" width="100">
          <span v-if="row.unitPrice">{{ Utils.formatter.money(row.unitPrice, {currency: row.currency}) }}</span>
        </el-table-column>
        <el-table-column label="备注" prop="remark"/>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ orderGrid.selection.length }} 个订单</span>
          <div class="flex gap-2">
            <el-button @click="showOrderSelector = false">取消</el-button>
            <el-button :disabled="orderGrid.selection.length === 0" type="primary" @click="handleConfirmSelect">确定 ({{ orderGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref, useTemplateRef, watch} from 'vue'
import {Back, Delete, Edit, List, Plus, Refresh, Save} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import type BulkBudgetDto from "@/application/model/dto/BulkBudgetDto.ts";
import type BulkBudgetItemDto from "@/application/model/dto/BulkBudgetItemDto.ts";
import bulkBudgetApi from "@/application/api/bulkBudgetApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {SystemDefaults, SystemFormats} from "@/application/common/const.ts";
import Utils from "@/framework/util/Utils.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import type BudgetSaveCommand from "@/application/model/command/BudgetSaveCommand.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type {TableInstance} from 'element-plus';
import {get} from "@vueuse/core";
import BulkBudgetService from "@/application/service/BulkBudgetService.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";

const props = defineProps<{
  budget: BulkBudgetDto
}>()

const emits = defineEmits(['items-changed'])

const showOrderSelector = ref(false)
const loading = useLoading()
const bulkOrderTable = useTemplateRef<TableInstance>('bulkOrderTable')
const orderGrid = useDataGrid<BulkOrderDto>()

const {
  markChanged,
  startEdit,
  startEditAll,
  getChangedItems,
  merge,
  initial,
  restore,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<BulkBudgetItemDto>([])

const loadItems = async () => {
  try {
    loading.startLoading()
    const result = await bulkBudgetApi.listBudgetItems(props.budget.id!)
    initial(result)
  } finally {
    loading.finishLoading()
  }
}

const loadUnboundOrdersForSelector = async () => {
  try {
    orderGrid.startLoading()
    const rows = await bulkBudgetApi.listAvailableOrders(props.budget.id!)
    orderGrid.updateRows(rows)
  } catch (error) {
    console.error('加载订单失败:', error)
  } finally {
    orderGrid.finishLoading()
  }
}

const handleRowClick = (row: BulkOrderDto) => {
  get(bulkOrderTable)?.toggleRowSelection(row)
}

const handleConfirmSelect = async () => {
  const selectedOrders = orderGrid.selection
  if (selectedOrders.length === 0) {
    Notifier.messageWarning('请选择要绑定的订单')
    return
  }

  try {
    await bulkBudgetApi.addOrders(props.budget.id!, selectedOrders.map(order => order.id!))
    Notifier.messageSuccess('绑定成功')
    showOrderSelector.value = false
    await loadItems()
    emits('items-changed')
  } catch (error) {
    console.error('绑定订单失败:', error)
    Notifier.messageError('绑定订单失败')
  }
}

watch(showOrderSelector, (newVal) => {
  if (newVal) {
    loadUnboundOrdersForSelector()
  } else {
    orderGrid.clear()
  }
})

const handleUnbindOrder = async (item: BulkBudgetItemDto) => {
  await Notifier.messageConfirm(`确定要移除订单 ${item.bulkOrder?.no} 的绑定关系吗？`)
  await bulkBudgetApi.removeOrders(props.budget.id!, [item.bulkOrderId!])
  Notifier.messageSuccess('移除成功')
  await loadItems()
  emits('items-changed')
}

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对订单预算有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()
    const {changed} = getChangedItems()

    if (changed.length === 0) {
      merge()
      Notifier.messageWarning('没有需要保存的更改')
      return
    }

    const commands: BudgetSaveCommand[] = changed.map(item => ({
      item: item
    }))
    await bulkBudgetApi.saveBudgets(props.budget.id!, commands)
    Notifier.messageSuccess('保存成功')
    await loadItems()
    merge()
    emits('items-changed')
  } finally {
    loading.finishLoading()
  }
}

const handleRowDblClick = (row: EditableItem<BulkBudgetItemDto>) => {
  if (BulkBudgetService.canEdit(props.budget)) {
    startEdit(row)
  }
}


loadItems();

defineExpose({
  loadItems
})
</script>
