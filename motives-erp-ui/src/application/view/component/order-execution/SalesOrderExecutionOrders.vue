<template>
  <app-panel title="" :icon="List" :is-loading="ordersGrid.isLoading">
    <template #title>
      <span>相关订单</span>
      （<span>{{ ordersGrid.rows.length }}个</span>）
    </template>
    <template #buttons>
      <el-button type="success" :icon="Check" @click="saveAllBudgets()" v-if="isAnyEditing && hasOrders" :loading="saving.isLoading">保存</el-button>
      <el-button type="primary" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && hasOrders">编辑预算</el-button>
      <el-button type="primary" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing && hasOrders">取消</el-button>
      <el-button type="primary" :icon="Plus" @click="showOrderSelector = true">添加订单</el-button>
      <el-button type="primary" :icon="Refresh" @click="loadOrders()">刷新</el-button>
    </template>

    <el-table row-key="id" border :data="editableOrders" show-overflow-tooltip empty-text="暂无相关订单" @row-dblclick="handleRowDblClick">
      <el-table-column label="订单编号" prop="orderNo" width="150" :formatter="appGridFormatter.onEmpty('待生成')"/>
      <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderStatus)"/>
      <el-table-column label="客户订单号" prop="customerOrderNo" width="120"/>
      <el-table-column label="客户子单号" prop="customerOrderItemNo" width="120"/>
      <el-table-column label="款号" prop="styleNo" width="120"/>
      <el-table-column label="品名" prop="productName" width="120"/>
      <el-table-column label="尺码" prop="sizes" width="150" :formatter="appGridFormatter.array()"/>
      <el-table-column label="颜色" prop="colors" width="150" :formatter="appGridFormatter.array()"/>
      <el-table-column label="单价" prop="unitPrice" align="right" width="100" v-slot="{row}">
        <span v-if="row.unitPrice" size="small">{{ Utils.formatter.money(row.unitPrice, {currency: row.currency}) }}</span>
      </el-table-column>
      <el-table-column label="交期" prop="deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
      <el-table-column label="加工费" align="right" width="100" header-align="center" v-slot="{row}">
        <template v-if="row.isEditing">
          <inline-editor v-model="row.budget.processingFee" type="number" :precision="2" :is-editing="row.isEditing" @input="handleBudgetChange(row)" @change="handleBudgetChange(row)"/>
        </template>
        <span v-else-if="row.budget?.processingFee" size="small">{{ Utils.formatter.money(row.budget.processingFee, {currency: row.currency}) }}</span>
      </el-table-column>
      <el-table-column label="物料费" align="right" width="100" header-align="center" v-slot="{row}">
        <template v-if="row.isEditing">
          <inline-editor v-model="row.budget.materialFee" type="number" :precision="2" :is-editing="row.isEditing" @input="handleBudgetChange(row)" @change="handleBudgetChange(row)"/>
        </template>
        <span v-else-if="row.budget?.materialFee" size="small">{{ Utils.formatter.money(row.budget.materialFee, {currency: row.currency}) }}</span>
      </el-table-column>
      <el-table-column label="运输费" align="right" width="100" header-align="center" v-slot="{row}">
        <template v-if="row.isEditing">
          <inline-editor v-model="row.budget.shippingFee" type="number" :precision="2" :is-editing="row.isEditing" @input="handleBudgetChange(row)" @change="handleBudgetChange(row)"/>
        </template>
        <span v-else-if="row.budget?.shippingFee" size="small">{{ Utils.formatter.money(row.budget.shippingFee, {currency: row.currency}) }}</span>
      </el-table-column>
      <el-table-column label="管理费" align="right" width="100" header-align="center" v-slot="{row}">
        <template v-if="row.isEditing">
          <inline-editor v-model="row.budget.managementFee" type="number" :precision="2" :is-editing="row.isEditing" @input="handleBudgetChange(row)" @change="handleBudgetChange(row)"/>
        </template>
        <span v-else-if="row.budget?.managementFee" size="small">{{ Utils.formatter.money(row.budget.managementFee, {currency: row.currency}) }}</span>
      </el-table-column>
      <el-table-column label="其他费" align="right" width="100" header-align="center" v-slot="{row}">
        <template v-if="row.isEditing">
          <inline-editor v-model="row.budget.otherFee" type="number" :precision="2" :is-editing="row.isEditing" @input="handleBudgetChange(row)" @change="handleBudgetChange(row)"/>
        </template>
        <span v-else-if="row.budget?.otherFee" size="small">{{ Utils.formatter.money(row.budget.otherFee, {currency: row.currency}) }}</span>
      </el-table-column>
      <el-table-column label="总费用" align="right" width="100" header-align="center" v-slot="{row}">
        <span v-if="row.budget?.totalFee" size="small">{{ Utils.formatter.money(row.budget.totalFee, {currency: row.currency}) }}</span>
      </el-table-column>
      <el-table-column label="GP" align="right" width="100" header-align="center" v-slot="{row}">
        <span v-if="row.budget?.gp != null" size="small">{{ Utils.formatter.number(row.budget.gp, {digits: 2}) }}%</span>
      </el-table-column>
      <el-table-column label="备注" prop="remark" min-width="200"/>
      <el-table-column label="操作" width="100" fixed="right" align="center">
        <template #default="{row}">
          <el-button type="danger" size="small" :icon="Delete" @click="handleUnbindOrder(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <sales-order-stat-line :sales-orders="ordersGrid.rows"/>
    <sales-order-selector v-model="showOrderSelector" :order-loader="loadUnboundOrders" @confirm="handleBindOrders"/>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, ref} from 'vue'
import {Back, Check, Delete, Edit, List, Plus, Refresh} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto.ts";
import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto.ts";
import salesOrderExecutionApi from "@/application/api/salesOrderExecutionApi.ts";
import salesOrderApi from "@/application/api/salesOrderApi.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import SalesOrderSelector from "@/application/view/component/select/SalesOrderSelector.vue";
import Notifier from "@/framework/util/Notifier.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SalesOrderStatLine from "@/application/view/component/order/SalesOrderStatLine.vue";
import Utils from "@/framework/util/Utils.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import {useLoading} from "@/framework/util/UseLoading.ts";

interface EditableOrder extends SalesOrderDto {
  isEditing: boolean;
  isChanged: boolean;
  budget: NonNullable<SalesOrderDto['budget']>;
}

const orders = defineModel<SalesOrderDto[]>('orders')

const props = defineProps<{
  execution: SalesOrderExecutionDto
}>()

const emits = defineEmits(['orders-changed'])

const ordersGrid = useDataGrid<SalesOrderDto>()
const showOrderSelector = ref(false)
const editableOrders = ref<EditableOrder[]>([])
const saving = useLoading()

const hasOrders = computed(() => editableOrders.value.length > 0)
const isAnyEditing = computed(() => editableOrders.value.some(item => item.isEditing))

const formatMoney = (value: number | null | undefined) => {
  if (value == null) return '-'
  return Utils.formatter.number(value, {digits: 2})
}

const formatGp = (value: number | null | undefined) => {
  if (value == null) return '-'
  return Utils.formatter.number(value, {digits: 2}) + '%'
}

const calculateTotalFee = (order: EditableOrder) => {
  if (!order.budget) {
    order.budget = {}
  }
  const processingFee = order.budget.processingFee || 0
  const materialFee = order.budget.materialFee || 0
  const shippingFee = order.budget.shippingFee || 0
  const managementFee = order.budget.managementFee || 0
  const otherFee = order.budget.otherFee || 0
  order.budget.totalFee = processingFee + materialFee + shippingFee + managementFee + otherFee
  calculateGp(order)
}

const calculateGp = (order: EditableOrder) => {
  if (!order.budget) {
    order.budget = {}
  }
  const unitPrice = order.unitPrice
  const totalFee = order.budget.totalFee
  if (unitPrice != null && totalFee != null && unitPrice > 0) {
    const gp = ((unitPrice - totalFee) / unitPrice) * 100
    order.budget = {
      ...order.budget,
      gp: Number(gp.toFixed(2))
    }
  } else {
    order.budget = {
      ...order.budget,
      gp: null
    }
  }
}

const handleBudgetChange = (order: EditableOrder) => {
  order.isChanged = true
  calculateTotalFee(order)
}

const startEditAll = () => {
  editableOrders.value.forEach(order => {
    order.isEditing = true
    if (!order.budget) {
      order.budget = {}
    }
  })
}

const cancelEdit = () => {
  editableOrders.value.forEach(order => {
    order.isEditing = false
    order.isChanged = false
  })
  loadOrders()
}

const handleRowDblClick = (row: EditableOrder) => {
  if (!row.isEditing) {
    row.isEditing = true
    if (!row.budget) {
      row.budget = {}
    }
  }
}

const saveAllBudgets = async () => {
  const changedOrders = editableOrders.value.filter(order => order.isChanged && order.isEditing)
  if (changedOrders.length === 0) {
    Notifier.messageWarning('没有需要保存的变更')
    return
  }

  try {
    saving.startLoading()
    const ordersToSave = changedOrders.map(editableOrder => ({
      id: editableOrder.id,
      budget: editableOrder.budget
    } as SalesOrderDto))
    await salesOrderExecutionApi.batchSaveBudget(props.execution.id!, ordersToSave)
    Notifier.messageSuccess('保存成功')
    cancelEdit()
    emits('orders-changed')
  } catch (error) {
    console.error('保存订单预算失败:', error)
    const errorMessage = error instanceof Error ? error.message : '保存失败'
    Notifier.messageError(`保存失败: ${errorMessage}`)
  } finally {
    saving.finishLoading()
  }
}

const loadOrders = async () => {
  try {
    ordersGrid.startLoading()
    const result = await salesOrderExecutionApi.listBoundOrders(props.execution.id!)
    ordersGrid.updateRows(result)
    orders.value = result
    editableOrders.value = result.map(order => {
      const orderCopy = {...order}
      if (orderCopy.budget) {
        orderCopy.budget = {
          processingFee: orderCopy.budget.processingFee,
          materialFee: orderCopy.budget.materialFee,
          shippingFee: orderCopy.budget.shippingFee,
          managementFee: orderCopy.budget.managementFee,
          otherFee: orderCopy.budget.otherFee,
          totalFee: orderCopy.budget.totalFee,
          gp: orderCopy.budget.gp
        }
      } else {
        orderCopy.budget = {}
      }
      calculateTotalFee(orderCopy as EditableOrder)
      return {
        ...orderCopy,
        isEditing: false,
        isChanged: false
      } as EditableOrder
    })
  } catch (error) {
    console.error('加载订单失败:', error)
    ordersGrid.updateRows([])
    editableOrders.value = []
  } finally {
    ordersGrid.finishLoading()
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
  await Notifier.messageConfirm(`确定要移除订单 ${order.orderNo} 的绑定关系吗？`)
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

loadOrders();
</script>

