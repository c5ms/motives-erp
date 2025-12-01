<template>
  <el-dialog v-model="visible" title="选择订单" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
    <div class="mb-4">
      <el-button type="primary" :icon="Refresh" @click="loadOrders" :loading="orderGrid.isLoading">刷新</el-button>
    </div>

    <el-table row-key="id"
              ref="salesOrderTable"
              border
              native-scrollbar
              :data="orderGrid.rows"
              show-overflow-tooltip
              empty-text="暂无可绑定的订单"
              @selection-change="(selection:SalesOrderDto[])=>orderGrid.select(selection)"
              @row-click="handleRowClick"
              :default-sort="{ prop: 'id', order: 'descending' }">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="订单编号" prop="orderNo" width="140"/>
      <el-table-column label="客户订单号" prop="customerOrderNo" width="120" :formatter="appGridFormatter.onEmpty('待定')"/>
      <el-table-column label="客户子单号" prop="customerOrderItemNo" width="120"/>
      <el-table-column label="客户" prop="customerName" width="120" :formatter="appGridFormatter.onEmpty('未知')"/>
      <el-table-column label="款号" prop="styleNo" width="120"/>
      <el-table-column label="品名" prop="productName" width="120"/>
      <el-table-column label="尺码" prop="sizes" width="150" :formatter="appGridFormatter.array()"/>
      <el-table-column label="颜色" prop="colors" width="150" :formatter="appGridFormatter.array()"/>
      <el-table-column label="状态" prop="status" width="100" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderStatus)" sortable/>
      <el-table-column label="交货日期" prop="deliveryDate" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
      <el-table-column label="单价" prop="unitPrice" align="right" width="100" :formatter="appGridFormatter.money('CNY')"/>
      <el-table-column label="备注" prop="remark" min-width="200"/>
    </el-table>

    <template #footer>
      <div class="flex justify-between items-center">
        <span class="text-gray-600">已选择 {{ orderGrid.selection.length }} 个订单</span>
        <div class="flex gap-2">
          <el-button @click="handleCancel">取消</el-button>
          <el-button type="primary" @click="handleConfirm" :disabled="orderGrid.selection.length === 0">确定 ({{ orderGrid.selection.length }})</el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import {useTemplateRef, watch} from 'vue'
import {Refresh} from "@icon-park/vue-next"
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx"
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto"
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts"
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type {TableInstance} from 'element-plus'
import {get} from "@vueuse/core";
import {SystemFormats} from "@/application/common/const.ts";

const props = defineProps<{
  orderLoader: () => Promise<SalesOrderDto[]>
}>()

const emit = defineEmits<{
  'confirm': [orders: SalesOrderDto[]]
}>()

const salesOrderTable = useTemplateRef<TableInstance>('salesOrderTable')
const visible = defineModel<boolean>('modelValue')
const orderGrid = useDataGrid<SalesOrderDto>()

const loadOrders = async () => {
  try {
    orderGrid.startLoading()
    const rows = await props.orderLoader()
    orderGrid.updateRows(rows)
  } catch (error) {
    console.error('加载订单失败:', error)
  } finally {
    orderGrid.finishLoading()
  }
}

const handleCancel = () => {
  visible.value = false
}

const handleConfirm = () => {
  emit('confirm', orderGrid.selection)
  visible.value = false
}

const handleRowClick = (row: SalesOrderDto) => {
  get(salesOrderTable)?.toggleRowSelection(row)
}

watch(visible, (newVal) => {
  if (newVal) {
    loadOrders()
  } else {
    orderGrid.clear()
  }
})
</script>

