<template>
  <app-panel :icon="List">
    <template #title>
      <span>排产项目</span>
    </template>
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddSchedule()" :disabled="!permissions.add()">添加排产</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无合同项目" native-scrollbar row-key="id" show-overflow-tooltip>
      <el-table-column label="排产ID" prop="scheduleId" width="100" align="right"/>
      <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
        <sales-order-no-render v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
      </el-table-column>
      <el-table-column label="客户订单号" width="150" v-slot="{row}">
        {{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}
      </el-table-column>
      <el-table-column label="款号" prop="salesOrder.styleNo" width="100"/>
      <el-table-column label="订单交期" prop="salesOrder.deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
      <el-table-column label="订单数量" prop="salesOrder.totalQuantity" width="100" align="right"/>
      <el-table-column label="工厂交期" prop="schedule.deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
      <el-table-column label="结算单价" width="120" v-slot="{row}" align="right">
        {{ row.unitPrice ? utils.formatter.money(row.unitPrice) : '' }}
      </el-table-column>
      <el-table-column label="结算币种" prop="currency" width="80" align="center"/>
      <el-table-column label="生产数量" prop="quantity" width="100" align="right"/>
      <el-table-column label="总金额" width="120" v-slot="{row}" align="right">
        {{ row.totalAmount ? utils.formatter.money(row.totalAmount,{currency: row.currency}) : '' }}
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right" align="center" v-slot="{row}">
        <el-button type="danger" :icon="Delete" @click="handleDeleteItem(row)" :loading="loading.isLoading" :disabled="!permissions.delete(row)">删除</el-button>
      </el-table-column>
    </el-table>
    <div class="mt-2 text-right bg-white p-2">
      <div class="text-red-600 font-bold text-lg">
        <span>总数量：{{ totalQuantity }}</span>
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

    <el-dialog v-model="showScheduleSelector" title="选择排产" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4">
        <el-button type="primary" :icon="Refresh" @click="loadSchedulesForSelector" :loading="scheduleGrid.isLoading">刷新</el-button>
      </div>
      <el-table row-key="id" ref="scheduleTable" border native-scrollbar :data="scheduleGrid.rows" show-overflow-tooltip empty-text="暂无可选择的排产" @selection-change="(selection: ProductionScheduleDto[])=>scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="ID" prop="id" width="80" />
        <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
          <sales-order-no-render v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
        </el-table-column>
        <el-table-column label="客户订单号" width="150" v-slot="{row}">
          {{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}
        </el-table-column>
        <el-table-column label="款号" prop="salesOrder.styleNo" width="100"/>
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
import {Delete, List, Plan, Refresh} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type {ProductionContractItemDto} from "@/application/model/dto/ProductionContractItemDto";
import productionContractApi from "@/application/api/productionContractApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import utils from "@/framework/util/Utils.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import SalesOrderNoRender from "@/application/view/component/order/SalesOrderNoRender.vue";

const props = defineProps<{
  items: ProductionContractItemDto[];
  contractId?: number;
  contractStatus?: string;
}>()

const permissions = {
  add() {
    return props.contractStatus === ProductionContractStatus.DRAFT.name || props.contractStatus === ProductionContractStatus.REVOKED.name;
  },
  delete(item: ProductionContractItemDto) {
    return (props.contractStatus === ProductionContractStatus.DRAFT.name || props.contractStatus === ProductionContractStatus.REVOKED.name) && !!item.id;
  }
}

const totalQuantity = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return 0
  }
  return props.items.reduce((sum, item) => sum + (item.quantity || 0), 0)
})

const amountByCurrency = computed(() => {
  const currencyMap = new Map<string, number>()
  
  if (!props.items || !Array.isArray(props.items)) {
    return []
  }
  
  for (const item of props.items) {
    const amount = item.totalAmount || 0
    const currency = item.currency || 'CNY'
    const currentAmount = currencyMap.get(currency) || 0
    currencyMap.set(currency, currentAmount + amount)
  }
  
  return Array.from(currencyMap.entries()).map(([currency, amount]) => ({
    currency,
    amount,
    formatted: utils.formatter.money(amount, {currency, digits: 2})
  }))
})

const formattedTotalAmount = computed(() => {
  if (amountByCurrency.value.length === 0) {
    return utils.formatter.money(0, {currency: 'CNY', digits: 2})
  }
  return amountByCurrency.value[0].formatted
})

const emits = defineEmits(['saved'])

const loading = useLoading()
const showScheduleSelector = ref(false)
const scheduleGrid = useDataGrid<ProductionScheduleDto>()
const scheduleTable = useTemplateRef<{toggleRowSelection: (row: ProductionScheduleDto) => void}>('scheduleTable')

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
  } catch (error) {
    console.error('添加排产失败:', error)
    Notifier.messageError('添加失败')
  } finally {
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
  } catch (error) {
    console.error('删除合同项失败:', error)
    Notifier.messageError('删除失败')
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
