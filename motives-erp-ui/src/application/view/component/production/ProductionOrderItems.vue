<template>
  <app-panel :icon="List">
    <template #title>
      <span>加工项目</span>
    </template>
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddProductionPlan()">添加生产计划</el-button>
      <el-button type="danger" :loading="loading.isLoading" :icon="Delete" @click="handleDeleteSelected()" :disabled="selectedItemIds.length === 0">删除选中</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无加工项目" native-scrollbar row-key="id" show-overflow-tooltip @selection-change="handleSelectionChange">
      <el-table-column type="expand" width="50" v-slot="{row}">
        <div class="p-4 pl-12">
          <el-table :data="row.details || []" border size="small" empty-text="暂无加工明细">
            <el-table-column label="订单项" width="180" v-slot="{row: detail}">
              <div v-if="detail.salesOrderItem" class="space-x-1 flex">
                <span>{{ detail.salesOrderItem.color || '-' }}</span>
                <span>-</span>
                <span>{{ detail.salesOrderItem.size || '-' }}</span>
                <span>-</span>
                <span>
                  <span>{{ detail.salesOrderItem.totalQuantity || 0 }}</span>
                </span>
              </div>
              <span v-else class="text-gray-400">-</span>
            </el-table-column>
            <el-table-column label="生产需求ID" prop="productionRequirementId" width="120"/>
            <el-table-column label="加工数量" prop="quantity" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
          </el-table>
        </div>
      </el-table-column>
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="#" prop="id" width="60"/>
      <el-table-column label="生产计划ID" prop="productionPlanId" width="120"/>
      <el-table-column label="销售订单" width="120" v-slot="{row}">
        <span v-if="row.productionPlan?.salesOrder?.no">{{ row.productionPlan.salesOrder.no }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="客户" width="120" v-slot="{row}">
        <span v-if="row.productionPlan?.customer?.name">{{ row.productionPlan.customer.name }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="款号" width="100" v-slot="{row}">
        <span v-if="row.productionPlan?.styleNo">{{ row.productionPlan.styleNo }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="加工明细数量" width="120" v-slot="{row}">
        <span>{{ row.details?.length || 0 }}</span>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showProductionPlanSelector" title="选择生产计划" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4 space-y-4">
        <el-form :model="productionPlanFilter" inline label-width="6em">
          <el-form-item label="客户">
            <customer-select v-model="productionPlanFilter.customerId" clearable placeholder="请选择客户" style="width: 200px"/>
          </el-form-item>
          <el-form-item label="款号">
            <el-input v-model.trim="productionPlanFilter.styleNo" clearable placeholder="请输入款号" style="width: 200px"/>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="applyProductionPlanFilter" :loading="productionPlanGrid.isLoading">查询</el-button>
            <el-button :icon="Undo" @click="resetProductionPlanFilter">重置</el-button>
            <el-button type="primary" :icon="Refresh" @click="loadProductionPlansForSelector" :loading="productionPlanGrid.isLoading">刷新</el-button>
          </el-form-item>
        </el-form>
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
import {computed, ref, useTemplateRef, watch} from "vue";
import {Delete, List, Plan, Refresh, Search, Undo} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type {ProductionOrderItemDto} from "@/application/model/dto/ProductionOrderItemDto";
import productionOrderApi from "@/application/api/productionOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto";
import type ProductionPlanQuery from "@/application/model/query/ProductionPlanQuery";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import ProductionScheduleStatus from "@/application/model/enums/ProductionScheduleStatus.ts";

const props = defineProps<{
  items: ProductionOrderItemDto[];
  orderId?: number;
}>()

const emits = defineEmits(['saved'])

const loading = useLoading()
const selectedItemIds = ref<number[]>([])
const showProductionPlanSelector = ref(false)
const productionPlanGrid = useDataGrid<ProductionPlanDto>()
const productionPlanTable = useTemplateRef<{toggleRowSelection: (row: ProductionPlanDto) => void}>('productionPlanTable')
const allProductionPlans = ref<ProductionPlanDto[]>([])
const productionPlanFilter = ref<ProductionPlanQuery>({
  scheduleStatus: ProductionScheduleStatus.PENDING
})

const handleSelectionChange = (selection: ProductionOrderItemDto[]) => {
  selectedItemIds.value = selection.map(item => item.id!).filter(id => id != null)
}

const handleAddProductionPlan = () => {
  if (!props.orderId) {
    Notifier.messageWarning('请先保存加工单')
    return
  }
  resetProductionPlanFilter()
  showProductionPlanSelector.value = true
}

const loadProductionPlansForSelector = async () => {
  if (!props.orderId) {
    Notifier.messageWarning('请先保存加工单')
    return
  }
  try {
    productionPlanGrid.startLoading()
    const result = await productionPlanApi.query(productionPlanFilter.value, {page: 0, size: 1000})
    allProductionPlans.value = result.content || []
    applyProductionPlanFilter()
  } catch (error) {
    console.error('加载生产计划失败:', error)
    Notifier.messageError('加载生产计划失败')
  } finally {
    productionPlanGrid.finishLoading()
  }
}

const filteredProductionPlans = computed(() => {
  let filtered = [...allProductionPlans.value]
  
  if (productionPlanFilter.value.customerId) {
    filtered = filtered.filter(plan => plan.customerId === productionPlanFilter.value.customerId)
  }
  
  if (productionPlanFilter.value.styleNo) {
    const styleNo = productionPlanFilter.value.styleNo.toLowerCase()
    filtered = filtered.filter(plan => plan.styleNo?.toLowerCase().includes(styleNo))
  }
  
  return filtered
})

const applyProductionPlanFilter = () => {
  productionPlanGrid.updateRows(filteredProductionPlans.value)
}

const resetProductionPlanFilter = () => {
  productionPlanFilter.value = {
    scheduleStatus: ProductionScheduleStatus.PENDING
  }
  applyProductionPlanFilter()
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

const handleDeleteSelected = async () => {
  if (selectedItemIds.value.length === 0) {
    return
  }
  await Notifier.messageConfirm('确认删除选中的加工项吗？')
  try {
    loading.startLoading()
    await productionOrderApi.deleteItems(selectedItemIds.value)
    Notifier.messageSuccess('删除成功')
    selectedItemIds.value = []
    emits('saved')
  } catch (error) {
    console.error('删除加工项失败:', error)
    Notifier.messageError('删除失败')
  } finally {
    loading.finishLoading()
  }
}

watch(() => showProductionPlanSelector.value, (show) => {
  if (show) {
    loadProductionPlansForSelector()
  }
})
</script>
