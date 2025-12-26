<template>
  <app-panel :icon="List">
    <template #title>
      <span>采购项目</span>
    </template>
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddSchedule()" :disabled="!permissions.add()">添加物料计划</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无合同项目" native-scrollbar row-key="id" show-overflow-tooltip>
      <el-table-column type="expand" width="50" v-slot="{row}">
        <div class="p-3 w-256 bg-blue-50">
          <purchase-contract-item-fees :contract="contract" :contract-item-id="row.id" @saved="handleExtraFeesSaved"/>
        </div>
      </el-table-column>
      <el-table-column label="计划ID" prop="scheduleId" width="60" align="right"/>
      <el-table-column label="订单编号" prop="salesOrderId" width="120" v-slot="{row}">
        <sales-order-detail-link v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
      </el-table-column>
      <el-table-column label="客户单号" width="140" v-slot="{row}">
        <span>{{ row.salesOrder?.customerOrderNo || '-' }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
      </el-table-column>
      <el-table-column label="订单款号" prop="salesOrder.styleNo" width="100"/>
      <el-table-column label="订单数量" width="100" align="right" v-slot="{row}">
        <span>{{ row.salesOrder?.totalQuantity != null ? utils.formatter.number(row.salesOrder.totalQuantity, {digits: 0}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="订单交期" width="100" align="center" v-slot="{row}">
        <span>{{ row.salesOrder?.deliveryDate ? utils.formatter.date(row.salesOrder.deliveryDate, SystemFormats.date) : '-' }}</span>
      </el-table-column>
      <el-table-column label="到料日期" width="100" align="center" v-slot="{row}">
        <span>{{ row.deliveryDate ? utils.formatter.date(row.deliveryDate, SystemFormats.date) : '-' }}</span>
      </el-table-column>
      <el-table-column label="供应品名" prop="supplierMaterial.name" />
      <el-table-column label="供应品号" prop="supplierMaterial.supplierProductNo" width="150"/>
      <el-table-column label="采购单位" prop="supplierMaterial.unit" width="100" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit, true)"/>
      <el-table-column label="采购数量" prop="quantity" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="采购单价" prop="price" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="含税总额" prop="totalAmountWithTax" width="120" align="right" v-slot="{row}">
        <span>{{ row.totalAmountWithTax != null ? utils.formatter.money(row.totalAmountWithTax, {currency: props.currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="税额" prop="taxAmount" width="120" align="right" v-slot="{row}">
        <span>{{ row.taxAmount != null ? utils.formatter.money(row.taxAmount, {currency: props.currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="附加费用" prop="extraFeeAmount" width="120" align="right" v-slot="{row}">
        <span>{{ row.extraFeeAmount != null ? utils.formatter.money(row.extraFeeAmount, {currency: props.currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right" align="center" v-slot="{row}">
        <el-button type="danger" :icon="Delete" @click="handleDeleteItem(row)" :loading="loading.isLoading" :disabled="!permissions.delete(row)">删除</el-button>
      </el-table-column>
    </el-table>
    <purchase-contract-item-stat-line :items="items" :currency="currency"/>

    <el-dialog v-model="showScheduleSelector" title="选择物料计划" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4">
        <el-button type="primary" :icon="Refresh" @click="loadSchedulesForSelector" :loading="scheduleGrid.isLoading">刷新</el-button>
      </div>
      <el-table row-key="id" ref="scheduleTable" border native-scrollbar :data="scheduleGrid.rows" show-overflow-tooltip empty-text="暂无可选择的物料计划" @selection-change="(selection: MaterialScheduleDto[])=>scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="ID" prop="id" width="80" />
        <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
          <sales-order-detail-link v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
        </el-table-column>
        <el-table-column label="客户单号" width="140" v-slot="{row}">
          <span>{{ row.salesOrder?.customerOrderNo || '-' }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
        </el-table-column>
        <el-table-column label="订单款号" prop="salesOrder.styleNo" width="100"/>
        <el-table-column label="供应商名称" width="150" v-slot="{row}">
          <span>{{ row.supplier?.shortName || '-' }}</span>
        </el-table-column>
        <el-table-column label="供应品名" prop="supplierMaterial.name" width="150" v-slot="{row}">
          <span v-if="row.supplierMaterial">{{ row.supplierMaterial.name }}</span>
          <span v-else-if="row.items && row.items.length > 0" class="text-gray-400">多物料</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="供应品号" prop="supplierMaterial.supplierProductNo" width="150" v-slot="{row}">
          <span v-if="row.supplierMaterial">{{ row.supplierMaterial.supplierProductNo || '-' }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="采购单位" prop="supplierMaterial.unit" width="100" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit, true)"/>
        <el-table-column label="采购数量" prop="quantity" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="交期" prop="deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
        <el-table-column label="采购单价" prop="unitPrice" width="120" align="right" v-slot="{row}">
          <span>{{ row.unitPrice != null ? utils.formatter.money(row.unitPrice, {currency: row.currency}) : '-' }}</span>
        </el-table-column>
        <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
        <el-table-column label="总金额" prop="totalAmount" width="120" align="right" v-slot="{row}">
          <span>{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, {currency: row.currency}) : '-' }}</span>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ scheduleGrid.selection.length }} 个物料计划</span>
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
import type {PurchaseContractItemDto} from "@/application/model/dto/PurchaseContractItemDto";
import purchaseContractApi from "@/application/api/purchaseContractApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import {get} from "@vueuse/core";
import {SystemFormats} from "@/application/common/const.ts";
import PurchaseContractStatus from "@/application/model/enums/PurchaseContractStatus.ts";
import utils from "@/framework/util/Utils.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import SalesOrderDetailLink from "@/application/view/component/sales-order/SalesOrderDetailLink.vue";
import PurchaseContractItemStatLine from "./PurchaseContractItemStatLine.vue";
import PurchaseContractItemFees from "./PurchaseContractItemFees.vue";
import type {PurchaseContractDto} from "@/application/model/dto/PurchaseContractDto.ts";

const props = defineProps<{
  items: PurchaseContractItemDto[];
  contractId?: number;
  contractStatus?: string;
  currency?: string;
  supplierName?: string;
  contract?: PurchaseContractDto;
}>()

const permissions = {
  add() {
    return props.contractStatus === PurchaseContractStatus.DRAFT.name || props.contractStatus === PurchaseContractStatus.REVOKED.name;
  },
  delete(item: PurchaseContractItemDto) {
    return (props.contractStatus === PurchaseContractStatus.DRAFT.name || props.contractStatus === PurchaseContractStatus.REVOKED.name) && !!item.id;
  }
}


const emits = defineEmits(['saved'])

const loading = useLoading()
const showScheduleSelector = ref(false)
const scheduleGrid = useDataGrid<MaterialScheduleDto>()
const scheduleTable = useTemplateRef<{toggleRowSelection: (row: MaterialScheduleDto) => void}>('scheduleTable')

const handleAddSchedule = () => {
  if (!permissions.add()) {
    Notifier.messageWarning('合同已生效，不允许添加物料计划')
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
    const rows = await purchaseContractApi.queryAvailableSchedules(props.contractId)
    scheduleGrid.updateRows(rows || [])
  } catch (error) {
    console.error('加载物料计划失败:', error)
    Notifier.messageError('加载物料计划失败')
  } finally {
    scheduleGrid.finishLoading()
  }
}

const handleScheduleRowClick = (row: MaterialScheduleDto) => {
  get(scheduleTable)?.toggleRowSelection(row)
}

const handleConfirmScheduleSelect = async () => {
  const selectedSchedules = scheduleGrid.selection
  if (selectedSchedules.length === 0) {
    Notifier.messageWarning('请选择要添加的物料计划')
    return
  }

  if (!props.contractId) {
    Notifier.messageWarning('请先保存合同')
    return
  }

  try {
    loading.startLoading()
    const scheduleIds = selectedSchedules.map(schedule => schedule.id!).filter(id => id != null)
    await purchaseContractApi.addItemsFromSchedules(props.contractId, scheduleIds)
    Notifier.messageSuccess('添加成功')
    showScheduleSelector.value = false
    emits('saved')
  }  finally {
    loading.finishLoading()
  }
}

const handleDeleteItem = async (row: PurchaseContractItemDto) => {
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
    await purchaseContractApi.removeItem(props.contractId, row.id)
    Notifier.messageSuccess('删除成功')
    emits('saved')
  }  finally {
    loading.finishLoading()
  }
}

const handleExtraFeesSaved = () => {
  emits('saved')
}

watch(() => showScheduleSelector.value, (show) => {
  if (show) {
    loadSchedulesForSelector()
  } else {
    scheduleGrid.clear()
  }
})
</script>

