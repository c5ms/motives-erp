<template>
  <app-panel :icon="List">
    <template #title>
      <span>收料单条目</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="handleSaveItems" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && permissions.edit()">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="handleCancelEdit" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddSchedule()" :disabled="!permissions.add()">添加物料采购计划</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无收料单条目"  row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column align="center" label="ID" prop="item.scheduleId" width="80"/>
      <el-table-column v-slot="{row}" label="业务" min-width="260">
        <bulk-order-cell v-if="row.item.bulkOrder" :bulk-order="row.item.bulkOrder" show-biz-type border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料" min-width="300">
          <material-cell v-if="row.item.material" :material="row.item.material" :columns="2" show-main border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="供应商" min-width="150">
        <supplier-cell v-if="row.item.supplier" :supplier="row.item.supplier" border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="数量信息" width="180">
        <div class="rich-cell-box">
          <div class="space-y-1 ">
            <div class="flex justify-between">
              <span class="text-gray-500">采购数量:</span>
              <span class="font-semibold">
                <template v-if="row.item.schedule?.scheduleQty != null">
                  {{ formatScheduleQtyInBaseUnit(row.item.schedule.scheduleQty, row.item.material) }}
                </template>
                <template v-else-if="row.item.receiveQty != null">
                  {{ utils.formatter.number(row.item.receiveQty, {digits: 2}) }}{{ row.item.material?.baseUnit ? ' ' + unitLabel(row.item.material.baseUnit) : '' }}
                </template>
                <template v-else>-</template>
              </span>
            </div>
            <div class="flex justify-between">
              <span class="text-gray-500">收料数量:</span>
              <template v-if="row.isEditing && permissions.edit()">
                <div class="flex items-center justify-end gap-1">
                  <div class="w-24">
                    <rich-cell-editor v-model="row.item.receiveQty" type="number" :precision="2" :is-editing="row.isEditing && permissions.edit()" @change="markChanged(row)"/>
                  </div>
                  <span v-if="row.item.material?.baseUnit">{{ unitLabel(row.item.material.baseUnit) }}</span>
                </div>
              </template>
              <span v-else class="text-orange-600 font-semibold">
                <template v-if="row.item.receiveQty != null">
                  {{ utils.formatter.number(row.item.receiveQty, {digits: 2}) }}{{ row.item.material?.baseUnit ? ' ' + unitLabel(row.item.material.baseUnit) : '' }}
                </template>
                <template v-else>-</template>
              </span>
            </div>
          </div>
        </div>
      </el-table-column>
      <el-table-column label="备注" prop="item.remark" min-width="200" class-name="rich-cell">
        <template v-slot="{row}">
          <rich-cell-editor v-if="row.isEditing && permissions.edit()" type="textarea"  v-model="row.item.remark"  :is-editing="row.isEditing && permissions.edit()" @change="markChanged(row)"/>
          <span v-else>{{ row.item.remark || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right" align="center" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing || !permissions.edit()"/>
          <el-button type="danger" :icon="Delete" @click="handleDeleteItem(row.item)" :loading="loading.isLoading" :disabled="!permissions.delete(row.item)">删除</el-button>
        </el-button-group>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showScheduleSelector" title="选择物料采购计划" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4">
        <el-button type="primary" :icon="Refresh" @click="loadSchedulesForSelector" :loading="scheduleGrid.isLoading">刷新</el-button>
      </div>
      <el-table row-key="id" ref="scheduleTable" border :data="scheduleGrid.rows" show-overflow-tooltip empty-text="暂无可选择的物料采购计划" @selection-change="(selection: MaterialPurchaseDto[])=>scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="ID" prop="id" width="80" />
        <el-table-column label="订单编号" prop="bulkOrder.no" width="130" v-slot="{row}">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
        </el-table-column>
        <el-table-column label="客户订单号" width="150" v-slot="{row}">
          {{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
        </el-table-column>
        <el-table-column label="款号" prop="bulkOrder.styleNo" width="100"/>
        <el-table-column label="订单交期" prop="bulkOrder.deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
        <el-table-column label="物料" min-width="240">
          <template #default="{row}">
            <material-cell v-if="row.material" :material="row.material" show-main border/>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="物料颜色" prop="materialColor" width="100"/>
        <el-table-column label="物料规格" prop="materialSize" width="100"/>
        <el-table-column label="供应商" prop="supplier.shortName" width="150"/>
        <el-table-column label="交期" prop="deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
        <el-table-column label="计划数量" width="130" v-slot="{row}" align="right">
          <span>{{ formatSchedulePlanQtyInBaseUnit(row) }}</span>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ scheduleGrid.selection.length }} 个物料采购计划</span>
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
import {Back, Check, Delete, Edit, List, Plan, Refresh} from "@icon-park/vue-next";
import type ProductionMaterialReceiptDto from "@/application/model/dto/ProductionMaterialReceiptDto.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type ProductionMaterialReceiptItemDto from "@/application/model/dto/ProductionMaterialReceiptItemDto.ts";
import productionMaterialReceiptApi from "@/application/api/productionMaterialReceiptApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type MaterialPurchaseDto from "@/application/model/dto/MaterialPurchaseDto.ts";
import {get} from "@vueuse/core";
import utils from "@/framework/util/Utils.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import {SystemFormats} from "@/application/common/const.ts";
import ProductionMaterialReceiptStatus from "@/application/model/enums/ProductionMaterialReceiptStatus.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import XEUtils from "xe-utils/ctor";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";

const unitLabel = (code?: string | null) => {
  if (!code) {
    return ''
  }
  return BizDictionary.MaterialUnit.findLabel(code) || code
}

const props = defineProps<{
  items: ProductionMaterialReceiptItemDto[];
  receiptId?: number;
  receipt?: ProductionMaterialReceiptDto;
}>()

const permissions = {
  add() {
    return (props.receipt?.status === ProductionMaterialReceiptStatus.DRAFT.name || props.receipt?.status === ProductionMaterialReceiptStatus.REVOKED.name) && !!props.receiptId;
  },
  edit() {
    return props.receipt?.status === ProductionMaterialReceiptStatus.DRAFT.name || props.receipt?.status === ProductionMaterialReceiptStatus.REVOKED.name;
  },
  delete(item: ProductionMaterialReceiptItemDto) {
    return (props.receipt?.status === ProductionMaterialReceiptStatus.DRAFT.name || props.receipt?.status === ProductionMaterialReceiptStatus.REVOKED.name) && !!item.id;
  }
}

const canAdd = computed(() => {
  return permissions.add();
});

const {
  markChanged,
  restore,
  getChangedItems,
  merge,
  initial,
  editableItems,
  isAnyChange,
  startEditAll,
  startEdit,
  isAnyEditing
} = useArrayEditor<ProductionMaterialReceiptItemDto>(props.items || [])

watch(() => props.items, (newItems) => {
  const rows = (newItems || []).map(i => {
    const scheduleQty = i?.purchase?.scheduleQty
    const rate = i?.material?.conversionRate
    if (scheduleQty != null && rate != null && XEUtils.isNumber(rate) && rate > 0) {
      const expected = scheduleQty * rate
      if (i.receiveQty == null || Math.abs(i.receiveQty - scheduleQty) < 1e-9) {
        i.receiveQty = expected
      }
    }
    return i
  })
  initial(rows)
}, {deep: true})

const handleRowDblClick = (row: EditableItem<ProductionMaterialReceiptItemDto>) => {
  if (permissions.edit() && !row.isEditing) {
    startEdit(row)
  }
}

const handleSaveItems = async () => {
  if (!permissions.edit()) {
    Notifier.messageWarning('收料单已生效，不允许修改')
    return
  }
  if (!props.receiptId) {
    Notifier.messageWarning('请先保存收料单')
    return
  }
  const {changed} = getChangedItems()
  if (changed.length === 0) {
    Notifier.messageWarning('没有需要保存的修改')
    return
  }
  try {
    loading.startLoading()
    const saved = await productionMaterialReceiptApi.updateItems(props.receiptId, changed)
    merge()
    Notifier.messageSuccess('保存成功')
    emits('saved')
  } catch (error) {
    console.error('保存失败:', error)
    Notifier.messageError('保存失败')
  } finally {
    loading.finishLoading()
  }
}

const handleCancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您有未保存的修改，确认要取消吗？')
  }
  restore()
}

const emits = defineEmits(['saved'])

const loading = useLoading()
const showScheduleSelector = ref(false)
const scheduleGrid = useDataGrid<MaterialPurchaseDto>()
const scheduleTable = useTemplateRef<{toggleRowSelection: (row: MaterialPurchaseDto) => void}>('scheduleTable')

const handleAddSchedule = () => {
  if (!permissions.add()) {
    Notifier.messageWarning('收料单已生效，不允许添加物料采购计划')
    return
  }
  if (!props.receiptId) {
    Notifier.messageWarning('请先保存收料单')
    return
  }
  showScheduleSelector.value = true
}

const loadSchedulesForSelector = async () => {
  if (!props.receiptId) {
    Notifier.messageWarning('请先保存收料单')
    return
  }
  try {
    scheduleGrid.startLoading()
    const rows = await productionMaterialReceiptApi.queryAvailableSchedules(props.receiptId)
    const existingScheduleIds = new Set(
      (props.items || [])
        .map((item: ProductionMaterialReceiptItemDto) => item.purchaseId)
        .filter((id: number | undefined): id is number => id != null)
    )
    const filteredRows = (rows || []).filter(schedule => {
      return schedule.id == null || !existingScheduleIds.has(schedule.id)
    })
    scheduleGrid.updateRows(filteredRows)
  } catch (error) {
    console.error('加载物料采购计划失败:', error)
    Notifier.messageError('加载物料采购计划失败')
  } finally {
    scheduleGrid.finishLoading()
  }
}

const handleScheduleRowClick = (row: MaterialPurchaseDto) => {
  get(scheduleTable)?.toggleRowSelection(row)
}

const formatScheduleQtyInBaseUnit = (scheduleQty: number | null | undefined, material: MaterialVo | null | undefined) => {
  if (scheduleQty == null) {
    return '-'
  }
  const rate = material?.conversionRate
  const baseQty = rate != null && XEUtils.isNumber(rate) && rate > 0 ? scheduleQty * rate : scheduleQty
  const u = material?.baseUnit ? unitLabel(material.baseUnit) : ''
  return `${utils.formatter.number(baseQty, {digits: 2})}${u ? ' ' + u : ''}`
}

const formatSchedulePlanQtyInBaseUnit = (row: MaterialPurchaseDto) => {
  if (row?.scheduleQty == null) {
    return '-'
  }
  const rate = row.material?.conversionRate
  const baseQty = rate != null && XEUtils.isNumber(rate) && rate > 0 ? row.scheduleQty * rate : row.scheduleQty
  const u = row.material?.baseUnit ? unitLabel(row.material.baseUnit) : ''
  return `${utils.formatter.number(baseQty, {digits: 2})}${u ? ' ' + u : ''}`
}

const handleConfirmScheduleSelect = async () => {
  const selectedSchedules = scheduleGrid.selection
  if (selectedSchedules.length === 0) {
    Notifier.messageWarning('请选择要添加的物料采购计划')
    return
  }

  if (!props.receiptId) {
    Notifier.messageWarning('请先保存收料单')
    return
  }

  try {
    loading.startLoading()
    const scheduleIds = selectedSchedules.map(schedule => schedule.id!).filter(id => id != null)
    await productionMaterialReceiptApi.addItemsFromSchedules(props.receiptId, scheduleIds)
    Notifier.messageSuccess('添加成功')
    showScheduleSelector.value = false
    emits('saved')
  }  finally {
    loading.finishLoading()
  }
}

const handleDeleteItem = async (row: ProductionMaterialReceiptItemDto) => {
  if (!permissions.delete(row)) {
    Notifier.messageWarning('收料单已生效，不允许删除收料单条目')
    return
  }
  if (!row.id || !props.receiptId) {
    return
  }
  await Notifier.messageConfirm('确认删除该收料单条目吗？')
  try {
    loading.startLoading()
    await productionMaterialReceiptApi.removeItem(props.receiptId, row.id)
    Notifier.messageSuccess('删除成功')
    emits('saved')
  }  finally {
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
