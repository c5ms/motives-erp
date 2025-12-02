<template>
  <app-panel title="" :icon="List" :is-loading="ordersGrid.isLoading">
    <template #title>
      <span>相关订单</span>
      （<span>{{ ordersGrid.rows.length }}个</span>）
    </template>
    <template #buttons>
      <el-button type="primary" :icon="Plus" @click="showOrderSelector = true">添加订单</el-button>
      <el-button type="primary" :icon="Refresh" @click="loadOrders()">刷新</el-button>
    </template>

    <el-table row-key="id" border :data="ordersGrid.rows" show-overflow-tooltip empty-text="暂无相关订单">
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
import {ref} from 'vue'
import {Delete, List, Plus, Refresh} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto.ts";
import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto.ts";
import salesOrderExecutionApi from "@/application/api/salesOrderExecutionApi.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import SalesOrderSelector from "@/application/view/component/select/SalesOrderSelector.vue";
import Notifier from "@/framework/util/Notifier.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SalesOrderStatLine from "@/application/view/component/order/SalesOrderStatLine.vue";
import Utils from "@/framework/util/Utils.ts";

const orders = defineModel<SalesOrderDto[]>('orders')

const props = defineProps<{
  execution: SalesOrderExecutionDto
}>()

const emits = defineEmits(['orders-changed'])

const ordersGrid = useDataGrid<SalesOrderDto>()
const showOrderSelector = ref(false)

const loadOrders = async () => {
  try {
    ordersGrid.startLoading()
    const result = await salesOrderExecutionApi.listBoundOrders(props.execution.id!)
    ordersGrid.updateRows(result)
    orders.value = result
  } catch (error) {
    console.error('加载订单失败:', error)
    ordersGrid.updateRows([])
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

