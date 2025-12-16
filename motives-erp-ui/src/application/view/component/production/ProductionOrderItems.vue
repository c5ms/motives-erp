<template>
  <app-panel :icon="List">
    <template #title>
      <span>加工项目</span>
    </template>
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddProductionPlan()">添加生产计划</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无加工项目" native-scrollbar row-key="id" show-overflow-tooltip>
      <el-table-column type="expand" width="50" v-slot="{row}">
        <production-order-details :item="row" @saved="handleDetailsSaved"/>
      </el-table-column>
      <el-table-column label="#" prop="id" width="60"/>
      <el-table-column label="订单编号" width="120" v-slot="{row}">
        <span v-if="row.salesOrder?.no">{{ row.salesOrder.no }}</span>
        <span v-else-if="row.productionPlan?.salesOrder?.no">{{ row.productionPlan.salesOrder.no }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="客户订单号" width="150" v-slot="{row}">
        <span v-if="row.salesOrder?.customerOrderNo">
          {{ row.salesOrder.customerOrderNo }}{{ row.salesOrder.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}
        </span>
        <span v-else-if="row.productionPlan?.salesOrder?.customerOrderNo">
          {{ row.productionPlan.salesOrder.customerOrderNo }}{{ row.productionPlan.salesOrder.customerOrderItemNo ? '-' + row.productionPlan.salesOrder.customerOrderItemNo : '' }}
        </span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="客户" width="120" v-slot="{row}">
        <span v-if="row.productionPlan?.customer?.name">{{ row.productionPlan.customer.name }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="款号" width="100" v-slot="{row}">
        <span v-if="row.productionPlan?.styleNo">{{ row.productionPlan.styleNo }}</span>
        <span v-else-if="row.salesOrder?.styleNo">{{ row.salesOrder.styleNo }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="交期" width="100" v-slot="{row}" align="center" :formatter="appGridFormatter.date(SystemFormats.date)">
        <span v-if="row.salesOrder?.deliveryDate">{{ row.salesOrder.deliveryDate }}</span>
        <span v-else-if="row.productionPlan?.salesOrder?.deliveryDate">{{ row.productionPlan.salesOrder.deliveryDate }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="件数" width="80" v-slot="{row}" align="right">
        <span v-if="row.salesOrder?.totalQuantity">{{ row.salesOrder.totalQuantity }}</span>
        <span v-else-if="row.productionPlan?.salesOrder?.totalQuantity">{{ row.productionPlan.salesOrder.totalQuantity }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right" align="center" v-slot="{row}">
        <el-button type="danger" :icon="Delete" @click="handleDeleteItem(row)" :loading="loading.isLoading">删除</el-button>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showProductionPlanSelector" title="选择生产计划" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4">
        <el-button type="primary" :icon="Refresh" @click="loadProductionPlansForSelector" :loading="productionPlanGrid.isLoading">刷新</el-button>
      </div>
      <el-table row-key="id" ref="productionPlanTable" border native-scrollbar :data="productionPlanGrid.rows" show-overflow-tooltip empty-text="暂无可选择的生产计划" @selection-change="(selection: ProductionPlanDto[])=>productionPlanGrid.select(selection)" @row-click="handleProductionPlanRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="订单编号" prop="salesOrder.no" width="120"/>
        <el-table-column label="客户订单号" width="120" v-slot="{row}">
          <span>{{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
        </el-table-column>
        <el-table-column label="客户" prop="customer.name" width="120"/>
        <el-table-column label="款号" prop="styleNo" width="100"/>
        <el-table-column label="排产状态" prop="scheduleStatus" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleStatus)"/>
        <el-table-column label="排产进度" width="200" v-slot="{row}">
          <progress-line :value="row.scheduleActual || 0" :total="(row.schedulePending || 0) + (row.scheduleActual || 0)"/>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ productionPlanGrid.selection.length }} 个生产计划</span>
          <div class="flex gap-2">
            <el-button @click="showProductionPlanSelector = false">取消</el-button>
            <el-button type="primary" @click="handleConfirmProductionPlanSelect" :disabled="productionPlanGrid.selection.length === 0">确定 ({{ productionPlanGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script setup lang="ts">
import {ref, useTemplateRef, watch} from "vue";
import {Delete, List, Plan, Refresh} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type {ProductionOrderItemDto} from "@/application/model/dto/ProductionOrderItemDto";
import productionOrderApi from "@/application/api/productionOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import ProductionOrderDetails from "@/application/view/component/production/ProductionOrderDetails.vue";
import {SystemFormats} from "@/application/common/const.ts";

const props = defineProps<{
  items: ProductionOrderItemDto[];
  orderId?: number;
}>()

const emits = defineEmits(['saved'])

const loading = useLoading()
const showProductionPlanSelector = ref(false)
const productionPlanGrid = useDataGrid<ProductionPlanDto>()
const productionPlanTable = useTemplateRef<{toggleRowSelection: (row: ProductionPlanDto) => void}>('productionPlanTable')

const handleAddProductionPlan = () => {
  if (!props.orderId) {
    Notifier.messageWarning('请先保存加工单')
    return
  }
  showProductionPlanSelector.value = true
}

const loadProductionPlansForSelector = async () => {
  if (!props.orderId) {
    Notifier.messageWarning('请先保存加工单')
    return
  }
  try {
    productionPlanGrid.startLoading()
    const rows = await productionOrderApi.listAvailableProductionPlans(props.orderId)
    productionPlanGrid.updateRows(rows)
  } catch (error) {
    console.error('加载生产计划失败:', error)
    Notifier.messageError('加载生产计划失败')
  } finally {
    productionPlanGrid.finishLoading()
  }
}

const handleProductionPlanRowClick = (row: ProductionPlanDto) => {
  get(productionPlanTable)?.toggleRowSelection(row)
}

const handleConfirmProductionPlanSelect = async () => {
  const selectedPlans = productionPlanGrid.selection
  if (selectedPlans.length === 0) {
    Notifier.messageWarning('请选择要添加的生产计划')
    return
  }

  if (!props.orderId) {
    Notifier.messageWarning('请先保存加工单')
    return
  }

  try {
    loading.startLoading()
    const planIds = selectedPlans.map(plan => plan.id!).filter(id => id != null)
    await productionOrderApi.addItemsFromPlans(props.orderId, planIds)
    Notifier.messageSuccess('添加成功')
    showProductionPlanSelector.value = false
    emits('saved')
  } catch (error) {
    console.error('添加生产计划失败:', error)
    Notifier.messageError('添加失败')
  } finally {
    loading.finishLoading()
  }
}

const handleDeleteItem = async (row: ProductionOrderItemDto) => {
  if (!row.id) {
    return
  }
  await Notifier.messageConfirm('确认删除该加工项吗？')
  try {
    loading.startLoading()
    await productionOrderApi.deleteItems([row.id])
    Notifier.messageSuccess('删除成功')
    emits('saved')
  } catch (error) {
    console.error('删除加工项失败:', error)
    Notifier.messageError('删除失败')
  } finally {
    loading.finishLoading()
  }
}

const handleDetailsSaved = () => {
  emits('saved')
}

watch(() => showProductionPlanSelector.value, (show) => {
  if (show) {
    loadProductionPlansForSelector()
  } else {
    productionPlanGrid.clear()
  }
})
</script>
