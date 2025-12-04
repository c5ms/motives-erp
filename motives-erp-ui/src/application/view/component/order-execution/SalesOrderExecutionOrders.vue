<template>
  <app-panel title="" :icon="List" :is-loading="loading.isLoading">
    <template #title>
      <span>相关订单</span>
      （<span>{{ editableOrders.length }}个</span>）
    </template>
    <template #buttons>


      <el-button type="primary" :icon="Plus" @click="showOrderSelector = true">添加订单</el-button>
      <el-button type="primary" :icon="Refresh" @click="loadOrders()">刷新</el-button>
    </template>

    <el-table row-key="id" border :data="editableOrders" show-overflow-tooltip native-scrollbar empty-text="暂无相关订单" @row-dblclick="handleRowDblClick">
      <el-table-column label="订单编号" prop="item.no" width="120" :formatter="appGridFormatter.onEmpty('待生成')"/>
      <!--      <el-table-column label="状态" prop="item.status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderStatus)"/>-->
      <el-table-column label="客户订单号" prop="item.customerOrderNo" width="120" v-slot="{row}">
        <span>{{ row.item.customerOrderNo + '' + (row.item.customerOrderItemNo ? '-' + row.item.customerOrderItemNo : '') }} </span>
      </el-table-column>
      <el-table-column label="款号" prop="item.styleNo" width="100"/>
      <!--      <el-table-column label="品名" prop="item.productName" width="100"/>-->
      <!--      <el-table-column label="尺码" prop="item.sizes" width="120" :formatter="appGridFormatter.array()"/>-->
      <el-table-column label="颜色" prop="item.colors" width="120" :formatter="appGridFormatter.array()"/>
      <el-table-column label="件数" prop="item.totalQuantity" width="80" :formatter="appGridFormatter.number()"/>
      <el-table-column label="单价" prop="item.unitPrice" width="100" v-slot="{row}" align="right">
        <span v-if="row.item.unitPrice">{{ Utils.formatter.money(row.item.unitPrice, {currency: row.item.currency}) }}</span>
      </el-table-column>
      <el-table-column label="预算状态" prop="item.budgetStatus" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.OrderBudgetStatus)"/>
      <el-table-column label="预算" align="center">
        <template #header>
          <el-button :loading="loading.isLoading" :icon="Check" @click="saveAll()" :disabled="!isAnyEditing">保存预算</el-button>
          <el-button :loading="loading.isLoading" :icon="Edit" @click="handleStartEditAll()" v-if="!isAnyEditing" :disabled="!canEditBudgets">编辑预算</el-button>
          <el-button :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消编辑</el-button>
          <el-button :loading="loading.isLoading" :icon="CheckOne" @click="submitBudgets()" :disabled="!canEditBudgets">提交预算</el-button>
        </template>
        <el-table-column label="加工费" prop="item.budget.processingFee" width="80" v-slot="{row}" align="right">
          <inline-editor v-if="row.isEditing && !isBudgetEffective(row)" v-model="row.item.budget!.processingFee" type="number" :precision="2" :is-editing="row.isEditing" :disabled="isBudgetEffective(row)" @change="() => markChanged(row)"/>
          <span class="font-bold text-blue-600" v-else-if="row.item.budget?.processingFee != null">{{ Utils.formatter.money(row.item.budget.processingFee, {currency: row.item.currency}) }}</span>
        </el-table-column>
        <el-table-column label="物料费" prop="item.budget.materialFee" width="80" v-slot="{row}" align="right">
          <inline-editor v-if="row.isEditing && !isBudgetEffective(row)" v-model="row.item.budget!.materialFee" type="number" :precision="2" :is-editing="row.isEditing" :disabled="isBudgetEffective(row)" @change="() => markChanged(row)"/>
          <span class="font-bold text-blue-600" v-else-if="row.item.budget?.materialFee != null">{{ Utils.formatter.money(row.item.budget.materialFee, {currency: row.item.currency}) }}</span>
        </el-table-column>
        <el-table-column label="运输费" prop="item.budget.shippingFee" width="80" v-slot="{row}" align="right">
          <inline-editor v-if="row.isEditing && !isBudgetEffective(row)" v-model="row.item.budget!.shippingFee" type="number" :precision="2" :is-editing="row.isEditing" :disabled="isBudgetEffective(row)" @change="() => markChanged(row)"/>
          <span class="font-bold text-blue-600" v-else-if="row.item.budget?.shippingFee != null">{{ Utils.formatter.money(row.item.budget.shippingFee, {currency: row.item.currency}) }}</span>
        </el-table-column>
        <el-table-column label="管理费" prop="item.budget.managementFee" width="80" v-slot="{row}" align="right">
          <inline-editor v-if="row.isEditing && !isBudgetEffective(row)" v-model="row.item.budget!.managementFee" type="number" :precision="2" :is-editing="row.isEditing" :disabled="isBudgetEffective(row)" @change="() => markChanged(row)"/>
          <span class="font-bold text-blue-600" v-else-if="row.item.budget?.managementFee != null">{{ Utils.formatter.money(row.item.budget.managementFee, {currency: row.item.currency}) }}</span>
        </el-table-column>
        <el-table-column label="其他费" prop="item.budget.otherFee" width="80" v-slot="{row}" align="right">
          <inline-editor v-if="row.isEditing && !isBudgetEffective(row)" v-model="row.item.budget!.otherFee" type="number" :precision="2" :is-editing="row.isEditing" :disabled="isBudgetEffective(row)" @change="() => markChanged(row)"/>
          <span class="font-bold text-blue-600" v-else-if="row.item.budget?.otherFee != null">{{ Utils.formatter.money(row.item.budget.otherFee, {currency: row.item.currency}) }}</span>
        </el-table-column>
        <el-table-column label="总费用" prop="item.budget.totalFee" width="80" v-slot="{row}" align="right">
          <span class="font-bold text-blue-600" v-if="row.item.budget?.totalFee != null">{{ Utils.formatter.money(row.item.budget.totalFee, {currency: row.item.currency}) }}</span>
        </el-table-column>
        <el-table-column label="GP(%)" prop="item.budget.gp" width="60" v-slot="{row}" align="right">
          <span class="font-bold text-blue-600">{{ row.item.budget?.gp != null ? Utils.formatter.number(row.item.budget.gp, {digits: 2}) + '%' : '-' }}</span>
        </el-table-column>
      </el-table-column>
      <el-table-column label="交期" prop="item.deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
      <el-table-column label="备注" prop="item.remark" min-width="200"/>
      <el-table-column label="操作" width="100" fixed="right" align="center">
        <template #default="{row}">
          <el-button type="danger" :icon="Delete" @click="handleUnbindOrder(row.item)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <sales-order-stat-line :sales-orders="editableOrders.map(item => item.item)"/>
    <sales-order-selector v-model="showOrderSelector" :order-loader="loadUnboundOrders" @confirm="handleBindOrders"/>
  </app-panel>
</template>

<script setup lang="ts">
import {ref, computed} from 'vue'
import {Back, Check, CheckOne, Delete, Edit, List, Plus, Refresh} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto.ts";
import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto.ts";
import salesOrderExecutionApi from "@/application/api/salesOrderExecutionApi.ts";
import SalesOrderSelector from "@/application/view/component/select/SalesOrderSelector.vue";
import Notifier from "@/framework/util/Notifier.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SalesOrderStatLine from "@/application/view/component/order/SalesOrderStatLine.vue";
import Utils from "@/framework/util/Utils.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import type {BudgetSaveCommand} from "@/application/model/command/BudgetSaveCommand.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

const props = defineProps<{
  execution: SalesOrderExecutionDto
}>()

const emits = defineEmits(['orders-changed'])

const showOrderSelector = ref(false)
const loading = useLoading()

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
} = useArrayEditor<SalesOrderDto>([])

const canEditBudgets = computed(() => {
  return editableOrders.length > 0 && editableOrders.some(order => order.item.budgetStatus !== 'EFFECTIVE')
})

const isBudgetEffective = (order: EditableItem<SalesOrderDto>) => {
  return order.item.budgetStatus === 'EFFECTIVE'
}

const loadOrders = async () => {
  try {
    loading.startLoading()
    const result = await salesOrderExecutionApi.listBoundOrders(props.execution.id!)
    initial(result)
  } finally {
    loading.finishLoading()
  }
}

const loadUnboundOrders = async () => {
  return await salesOrderExecutionApi.listAvailableOrders(props.execution.id!)
}

const handleBindOrders = async (selectedOrders: SalesOrderDto[]) => {
  if (selectedOrders.length === 0) {
    Notifier.messageWarning('请选择要绑定的订单')
    return
  }

  try {
    await salesOrderExecutionApi.addOrders(props.execution.id!, selectedOrders.map(order => order.id!))
    Notifier.messageSuccess('绑定成功')
    await loadOrders()
    emits('orders-changed')
  } catch (error) {
    console.error('绑定订单失败:', error)
    Notifier.messageError('绑定订单失败')
  }
}

const handleUnbindOrder = async (order: SalesOrderDto) => {
  await Notifier.messageConfirm(`确定要移除订单 ${order.no} 的绑定关系吗？`)
  try {
    await salesOrderExecutionApi.removeOrders(props.execution.id!, [order.id!])
    Notifier.messageSuccess('移除成功')
    await loadOrders()
    emits('orders-changed')
  } catch (error) {
    console.error('移除订单绑定失败:', error)
    Notifier.messageError('移除失败')
  }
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
      salesOrderId: order.id!,
      budget: order.budget!
    }))
    await salesOrderExecutionApi.saveBudgets(props.execution.id!, commands)
    Notifier.messageSuccess('保存成功')
    await loadOrders()
    merge()
    emits('orders-changed')
  } finally {
    loading.finishLoading()
  }
}

const handleRowDblClick = (row: EditableItem<SalesOrderDto>) => {
  if (!row.isEditing && !isBudgetEffective(row)) {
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
  if (editableOrders.length === 0) {
    Notifier.messageWarning('没有相关订单')
    return
  }

  const allBudgetStatusDone = editableOrders.every(order => order.item.budgetStatus === 'DRAFT' || order.item.budgetStatus === 'EFFECTIVE')
  
  if (!allBudgetStatusDone) {
    Notifier.messageError('请完成相关订单的预算')
    return
  }

  await Notifier.messageConfirm(`请确认所有预算已填写正确，并确认是否要提交预算？`)

  try {
    loading.startLoading()
    await salesOrderExecutionApi.submitBudgets(props.execution.id!)
    Notifier.messageSuccess('提交成功')
    await loadOrders()
    emits('orders-changed')
  } catch (error) {
    console.error('提交预算失败:', error)
    const errorMessage = error instanceof Error ? error.message : '提交失败'
    Notifier.messageError(`提交失败: ${errorMessage}`)
  } finally {
    loading.finishLoading()
  }
}

loadOrders();
</script>


