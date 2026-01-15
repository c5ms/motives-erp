<template>
  <app-panel :icon="List" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>相关订单</span>
      （<span>{{ editableOrders.length }}个</span>）
    </template>
    <template #buttons>
      <el-button :disabled="BulkPlanService.isClosed(props.plan)" :icon="Plus" type="primary" @click="showOrderSelector = true">添加订单</el-button>
      <el-button :icon="Refresh" type="primary" @click="loadOrders()">刷新</el-button>
    </template>

    <el-table :data="editableOrders" border empty-text="暂无相关订单" row-key="id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="ID" prop="item.id" width="60"/>
      <el-table-column v-slot="{row}" label="订单编号" prop="item.no" width="120">
        <bulk-order-link v-if="row.item.no" :no="row.item.no"/>
        <span v-else class="text-gray-400">待生成</span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="客户订单号" prop="item.customerOrderNo" width="120">
        <span>{{ row.item.customerOrderNo + '' + (row.item.customerOrderItemNo ? '-' + row.item.customerOrderItemNo : '') }} </span>
      </el-table-column>
      <el-table-column label="款号" prop="item.styleNo" width="100"/>
      <el-table-column label="品名" prop="item.productName" width="100"/>
      <el-table-column :formatter="appGridFormatter.number()" align="right" label="件数" prop="item.totalQuantity" width="60"/>
      <el-table-column v-slot="{row}" align="right" label="单价" prop="item.unitPrice" width="80">
        <span v-if="row.item.unitPrice">{{ Utils.formatter.money(row.item.unitPrice, {currency: row.item.currency}) }}</span>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.array()" label="颜色" prop="item.colors"/>
      <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="交期" prop="item.deliveryDate" width="100"/>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.BulkOrderBudgetStatus)" align="center" label="预算状态" prop="item.budgetStatus" width="80"/>
      <!--      <el-table-column label="预算" align="center">-->
      <!--        <template #header>-->
      <!--          <el-button :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing" :disabled="!isAnyEditing || BulkPlanService.isClosed(props.plan)">保存预算</el-button>-->
      <!--          <el-button :loading="loading.isLoading" :icon="Edit" @click="handleStartEditAll()" v-if="!isAnyEditing" :disabled="!canEditBudgets || BulkPlanService.isClosed(props.plan)">编辑预算</el-button>-->
      <!--          <el-button :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消编辑</el-button>-->
      <!--          <el-button :loading="loading.isLoading" :icon="CheckOne" @click="submitBudgets()" :disabled="!canEditBudgets || BulkPlanService.isClosed(props.plan)">提交预算</el-button>-->
      <!--        </template>-->
      <!--        <el-table-column label="加工费" prop="item.budget.processingFee" width="80" v-slot="{row}" align="right">-->
      <!--          <inline-editor v-model="row.item.budget.processingFee" type="number" :precision="2" :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" @change="() => markChanged(row)">-->
      <!--            <span>{{ Utils.formatter.money(row.item.budget.processingFee, {currency: row.item.currency}) }}</span>-->
      <!--          </inline-editor>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="物料费" prop="item.budget.materialFee" width="80" v-slot="{row}" align="right">-->
      <!--          <inline-editor v-model="row.item.budget!.materialFee" type="number" :precision="2" :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" @change="() => markChanged(row)">-->
      <!--            <span>{{ Utils.formatter.money(row.item.budget.materialFee, {currency: row.item.currency}) }}</span>-->
      <!--          </inline-editor>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="运输费" prop="item.budget.shippingFee" width="80" v-slot="{row}" align="right">-->
      <!--          <inline-editor v-model="row.item.budget!.shippingFee" type="number" :precision="2" :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" @change="() => markChanged(row)">-->
      <!--            <span>{{ Utils.formatter.money(row.item.budget.shippingFee, {currency: row.item.currency}) }}</span>-->
      <!--          </inline-editor>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="管理费" prop="item.budget.managementFee" width="80" v-slot="{row}" align="right">-->
      <!--          <inline-editor v-model="row.item.budget!.managementFee" type="number" :precision="2" :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" @change="() => markChanged(row)">-->
      <!--            <span>{{ Utils.formatter.money(row.item.budget.managementFee, {currency: row.item.currency}) }}</span>-->
      <!--          </inline-editor>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="其他费" prop="item.budget.otherFee" width="80" v-slot="{row}" align="right">-->
      <!--          <inline-editor v-model="row.item.budget!.otherFee" type="number" :precision="2" :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" @change="() => markChanged(row)">-->
      <!--            <span>{{ Utils.formatter.money(row.item.budget.otherFee, {currency: row.item.currency}) }}</span>-->
      <!--          </inline-editor>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="总费用" prop="item.budget.totalFee" width="80" v-slot="{row}" align="right">-->
      <!--          <span v-if="row.item.budget?.totalFee != null">{{ Utils.formatter.money(row.item.budget.totalFee, {currency: row.item.currency}) }}</span>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="GP(%)" prop="item.budget.gp" width="60" v-slot="{row}" align="right">-->
      <!--          <span>{{ row.item.budget?.gp != null ? Utils.formatter.number(row.item.budget.gp, {digits: 2}) + '%' : '-' }}</span>-->
      <!--        </el-table-column>-->
      <!--      </el-table-column>-->
      <el-table-column label="备注" min-width="200" prop="item.remark"/>
      <el-table-column align="center" fixed="right" label="操作" width="100">
        <template #default="{row}">
          <el-button :disabled="BulkPlanService.isClosed(props.plan)" :icon="Delete" type="danger" @click="handleUnbindOrder(row.item)">移除</el-button>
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
        <!--        <el-table-column label="尺码" prop="sizes" width="120" :formatter="appGridFormatter.array()"/>-->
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
import {computed, ref, useTemplateRef, watch} from 'vue'
import {Delete, List, Plus, Refresh} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import bulkPlanApi from "@/application/api/bulkPlanApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {SystemFormats} from "@/application/common/const.ts";
import Utils from "@/framework/util/Utils.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import type BudgetSaveCommand from "@/application/model/command/BudgetSaveCommand.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BulkOrderBudgetStatus from "@/application/model/enums/BulkOrderBudgetStatus.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type {TableInstance} from 'element-plus';
import {get} from "@vueuse/core";
import BulkPlanService from "@/application/service/BulkPlanService.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";

const props = defineProps<{
  plan: BulkPlanDto
}>()

const emits = defineEmits(['orders-changed'])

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
  editableItems: editableOrders,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<BulkOrderDto>([])

const canEditBudgets = computed(() => {
  return editableOrders.some(order => BulkPlanService.canEditBudget(order.item, props.plan))
})

const isBudgetEffective = (order: EditableItem<BulkOrderDto>) => {
  return order.item.budgetStatus === BulkOrderBudgetStatus.COMPLETED.name
}

const loadOrders = async () => {
  try {
    loading.startLoading()
    const result = await bulkPlanApi.listBoundOrders(props.plan.id!)
    initial(result)
  } finally {
    loading.finishLoading()
  }
}

const loadUnboundOrdersForSelector = async () => {
  try {
    orderGrid.startLoading()
    const rows = await bulkPlanApi.listAvailableOrders(props.plan.id!)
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
    await bulkPlanApi.addOrders(props.plan.id!, selectedOrders.map(order => order.id!))
    Notifier.messageSuccess('绑定成功')
    showOrderSelector.value = false
    await loadOrders()
    emits('orders-changed')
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

const handleUnbindOrder = async (order: BulkOrderDto) => {
  await Notifier.messageConfirm(`确定要移除订单 ${order.no} 的绑定关系吗？`)
  await bulkPlanApi.removeOrders(props.plan.id!, [order.id!])
  Notifier.messageSuccess('移除成功')
  await loadOrders()
  emits('orders-changed')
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

    const commands: BudgetSaveCommand[] = changed.map(order => ({
      bulkOrderId: order.id!,
      budget: order.budget!
    }))
    await bulkPlanApi.saveBudgets(props.plan.id!, commands)
    Notifier.messageSuccess('保存成功')
    await loadOrders()
    merge()
    emits('orders-changed')
  } finally {
    loading.finishLoading()
  }
}

const handleRowDblClick = (row: EditableItem<BulkOrderDto>) => {
  if (!isBudgetEffective(row) && !BulkPlanService.isClosed(props.plan)) {
    startEdit(row)
  }
}

const handleStartEditAll = () => {
  editableOrders.forEach(order => {
    if (!isBudgetEffective(order)) {
      startEdit(order)
    }
  })
}

const submitBudgets = async () => {
  await Notifier.messageConfirm(`请确认所有预算已填写正确，并确认是否要提交预算？`)
  try {
    loading.startLoading()
    await bulkPlanApi.submitBudgets(props.plan.id!)
    Notifier.messageSuccess('提交成功')
    await loadOrders()
    emits('orders-changed')
  } finally {
    loading.finishLoading()
  }
}

loadOrders();
</script>
