<template>
  <app-panel :icon="List">
    <template #title>
      <span>采购明细</span>
    </template>
    <template #buttons>
      <el-button :disabled="!permissions.add()" :icon="Plan" :loading="loading.isLoading" type="primary" @click="handleAddSchedule()">添加采购计划</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无合同项目" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column align="right" label="计划编号" prop="id" width="80"/>
      <el-table-column v-slot="{row}" label="业务" min-width="260">
        <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border/>
        <material-purchase-order-cell v-if="row.purchaseOrder" :order="row.purchaseOrder as any" border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料" min-width="300">
        <material-cell :columns="2" :material="row.material" show-main border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="数量·交期·金额" min-width="150">
        <div class="rich-cell-box text-xs flex flex-col space-y-0.5">
          <div class="flex items-center space-x-1">
            <span class="text-gray-500">数量</span>
            <span class="text-gray-800">{{ utils.formatter.number(row.quantity, {digits: 2}) || '-' }} {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}</span>
          </div>
          <div class="flex items-center space-x-1">
            <span class="text-gray-500">交期</span>
            <span class="text-gray-800">{{ row.deliveryDate ? utils.formatter.date(row.deliveryDate, SystemFormats.date) : '-' }}</span>
          </div>
          <div class="flex items-center space-x-1">
            <span class="text-gray-500">金额</span>
            <span class="font-bold text-orange-600">
              {{ utils.formatter.money(row.purchaseAmount ?? 0, {currency: props.currency}) }} + {{ utils.formatter.money(row.extraAmount ?? 0, {currency: props.currency}) }}
            </span>
            <el-button link :icon="List" type="primary" @click="handleShowFeesWindow(row)"/>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" label="收料工厂" min-width="130">
        <div class="rich-cell-box">
          <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory"/>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="100">
        <el-button :disabled="!permissions.delete(row)" :icon="Delete" :loading="loading.isLoading" type="danger" @click="handleDeleteItem(row)">删除</el-button>
      </el-table-column>
    </el-table>
    <purchase-contract-item-stat-line :currency="currency" :items="items"/>

    <el-dialog v-model="showScheduleSelector" :close-on-click-modal="false" :close-on-press-escape="false" title="选择采购计划" width="1320px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="scheduleGrid.isLoading" type="primary" @click="loadSchedulesForSelector">刷新</el-button>
      </div>
      <el-table ref="scheduleTable" :data="scheduleGrid.rows" border empty-text="暂无可选择的物料计划" row-key="id" show-overflow-tooltip @selection-change="(selection: MaterialPurchaseScheduleDto[])=>scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column align="center" type="selection" width="55"/>
        <el-table-column label="采购编号" prop="id" width="80"/>
        <el-table-column v-slot="{row}" label="订单编号" prop="bulkOrder.no" width="130">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
        </el-table-column>
        <el-table-column v-slot="{row}" label="客户订单号" width="140">
          <span>{{ row.bulkOrder?.po || '-' }}{{ row.bulkOrder?.poItem ? '-' + row.bulkOrder.poItem : '' }}</span>
        </el-table-column>
        <el-table-column label="订单款号" prop="bulkOrder.style.styleNo" width="100"/>
        <el-table-column v-slot="{row}" label="供应商" min-width="100">
          <span class="font-semibold text-blue-500">{{ row.supplier?.shortName || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="物料名称" min-width="130">
          <span>{{ row.material?.invoiceName || row.material?.code || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="品号" width="100">
          <span>{{ row.material?.supplierArticle || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="center" label="采购单位" width="80">
          <app-dict-render :dictionary="BizDictionary.MaterialUnit" :value="row.material?.purchaseUnit" plain/>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="采购数量" width="80">
          <span>{{ utils.formatter.number(row.quantity, {digits: 2}) || '-' }}</span>
        </el-table-column>
        <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="采购交期" prop="deliveryDate" width="100"/>
        <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Currency)" align="center" label="采购币种" prop="currency" width="80"/>
        <el-table-column v-slot="{row}" align="right" label="计划金额" prop="purchaseAmount" width="100">
          <span class="font-bold text-orange-600">{{ row.purchaseAmount != null ? utils.formatter.money(row.purchaseAmount, {currency: row.currency}) : '-' }}</span>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ scheduleGrid.selection.length }} 个物料计划</span>
          <div class="flex gap-2">
            <el-button @click="showScheduleSelector = false">取消</el-button>
            <el-button :disabled="scheduleGrid.selection.length === 0" type="primary" @click="handleConfirmScheduleSelect">确定 ({{ scheduleGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="showFeesWindow.visible" :title="`附加费用管理 - ${showFeesWindow.item?.material?.supplierArticle || ''}`">
      <material-purchase-contract-fees v-if="showFeesWindow.item?.id && contract"
                                       class="h-64"
                                       :contract="contract"
                                       :purchase-id="showFeesWindow.item.id"
                                       :schedule="showFeesWindow.item"
                                       @saved="handleFeesWindowSaved"/>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref, useTemplateRef, watch} from "vue";
import {Delete, List, Plan, Refresh} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import materialPurchaseContractApi from "@/application/api/materialPurchaseContractApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type { MaterialPurchaseScheduleDto } from "@/application/model/dto/MaterialPurchaseScheduleDto"
import {get} from "@vueuse/core";
import {SystemFormats} from "@/application/common/const.ts";
import PurchaseContractStatus from "@/application/model/dict/MaterialPurchaseContractStatus.ts";
import utils from "@/framework/util/Utils.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import PurchaseContractItemStatLine from "./MaterialPurchaseContractSchedulesStatLine.vue";
import MaterialPurchaseContractFees from "./MaterialPurchaseContractFees.vue";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialPurchaseOrderCell from "@/application/view/support/cell/MaterialPurchaseOrderCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import MaterialScheduleEditor from "@/application/view/domain/material/MaterialPurchaseScheduleEditor.vue";

const props = defineProps<{
  contractId?: number;
  contractStatus?: string;
  currency?: string;
  supplierName?: string;
  contract?: MaterialPurchaseContractDto;
}>()

const permissions = {
  add() {
    return props.contractStatus === PurchaseContractStatus.DRAFT.name
      || props.contractStatus === PurchaseContractStatus.REVOKED.name
      || props.contractStatus === PurchaseContractStatus.REFUSE.name;
  },
  delete(item: MaterialPurchaseScheduleDto) {
    return (props.contractStatus === PurchaseContractStatus.DRAFT.name
      || props.contractStatus === PurchaseContractStatus.REVOKED.name
      || props.contractStatus === PurchaseContractStatus.REFUSE.name) && !!item.id;
  }
}


const emits = defineEmits(['saved'])

const loading = useLoading()
const items = ref<MaterialPurchaseScheduleDto[]>([])

const loadItems = async () => {
  if (!props.contractId) {
    items.value = []
    return
  }
  try {
    const rows = await materialPurchaseContractApi.listSchedules(props.contractId)
    items.value = rows || []
  } catch (e) {
    console.error('加载采购明细失败:', e)
    items.value = []
  }
}

watch(() => props.contractId, loadItems, {immediate: true})
const showScheduleSelector = ref(false)
const scheduleGrid = useDataGrid<MaterialPurchaseScheduleDto>()
const scheduleTable = useTemplateRef<{ toggleRowSelection: (row: MaterialPurchaseScheduleDto) => void }>('scheduleTable')
const showFeesWindow = ref<{ visible: boolean, item: MaterialPurchaseScheduleDto | null }>({visible: false, item: null})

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
    const rows = await materialPurchaseContractApi.queryAvailableSchedules(props.contractId)
    scheduleGrid.updateRows(rows || [])
  } catch (error) {
    console.error('加载物料计划失败:', error)
    Notifier.messageError('加载物料计划失败')
  } finally {
    scheduleGrid.finishLoading()
  }
}

const handleScheduleRowClick = (row: MaterialPurchaseScheduleDto) => {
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
    await materialPurchaseContractApi.addItemsFromSchedules(props.contractId, scheduleIds)
    Notifier.messageSuccess('添加成功')
    showScheduleSelector.value = false
    await loadItems()
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const handleDeleteItem = async (row: MaterialPurchaseScheduleDto) => {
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
    await materialPurchaseContractApi.removeItem(props.contractId, row.id)
    Notifier.messageSuccess('删除成功')
    await loadItems()
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}


const handleShowFeesWindow = (row: MaterialPurchaseScheduleDto) => {
  showFeesWindow.value = {visible: true, item: row}
}

const handleFeesWindowSaved = async () => {
  await loadItems()
  const currentId = showFeesWindow.value.item?.id
  if (currentId) {
    const updated = items.value.find(s => s.id === currentId)
    showFeesWindow.value = {visible: true, item: updated ?? showFeesWindow.value.item}
  }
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

