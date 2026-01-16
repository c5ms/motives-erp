<template>
  <app-panel :icon="List">
    <template #title>
      <span>核料单条目</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="handleSaveItems" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && permissions.edit()">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="handleCancelEdit" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddOrder()" :disabled="!permissions.add()">添加订单</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无核料单条目"  row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="库存ID" prop="item.inventoryId" width="120" align="right"/>
      <el-table-column label="物料" prop="item.material.name" width="150"/>
      <el-table-column label="供应商" prop="item.supplier.shortName" width="150"/>
      <el-table-column label="当前库存数量" width="120" v-slot="{row}" align="right">
        <span v-if="row.item.currentStockQty != null">
          {{ utils.formatter.number(row.item.currentStockQty, {digits: 2}) }}{{ row.item.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.item.material.baseUnit) : '' }}
        </span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="生产使用数量" width="120" v-slot="{row}" align="right">
        <span v-if="row.item.productionUseQty != null">
          {{ utils.formatter.number(row.item.productionUseQty, {digits: 2}) }}{{ row.item.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.item.material.baseUnit) : '' }}
        </span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="余料数量" width="120" v-slot="{row}" align="right">
        <span v-if="row.item.remainderQty != null">
          {{ utils.formatter.number(row.item.remainderQty, {digits: 2}) }}{{ row.item.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.item.material.baseUnit) : '' }}
        </span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="实际库存数量" width="120" v-slot="{row}" align="right">
        <template v-if="row.isEditing && permissions.edit()">
          <div class="flex items-center justify-end gap-1">
            <inline-editor v-model="row.item.actualStockQty" type="number" :precision="2" :is-editing="row.isEditing && permissions.edit()" @change="handleActualStockQtyChange(row)"/>
            <span v-if="row.item.material?.baseUnit">{{ BizDictionary.MaterialUnit.findLabel(row.item.material.baseUnit) }}</span>
          </div>
        </template>
        <span v-else>
          <template v-if="row.item.actualStockQty != null">
            {{ utils.formatter.number(row.item.actualStockQty, {digits: 2}) }}{{ row.item.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.item.material.baseUnit) : '' }}
          </template>
          <template v-else>-</template>
        </span>
      </el-table-column>
      <el-table-column label="余料占比" prop="item.remainderRatio" width="100" align="right" v-slot="{row}">
        <span v-if="row.item.remainderRatio != null">{{ utils.formatter.number(row.item.remainderRatio, {digits: 2}) }}%</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="备注" prop="item.remark" min-width="200"/>
      <el-table-column label="操作" width="160" fixed="right" align="center" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing || !permissions.edit()"/>
          <el-button type="danger" :icon="Delete" @click="handleDeleteItem(row.item)" :loading="loading.isLoading" :disabled="!permissions.delete(row.item)">删除</el-button>
        </el-button-group>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showOrderSelector" title="选择订单" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4">
        <el-button type="primary" :icon="Refresh" @click="loadOrdersForSelector" :loading="orderGrid.isLoading">刷新</el-button>
      </div>
      <el-table row-key="id" ref="orderTable" border  :data="orderGrid.rows" show-overflow-tooltip empty-text="暂无可选择的订单" @selection-change="(selection: BulkOrderDto[])=>orderGrid.select(selection)" @row-click="handleOrderRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="订单编号" prop="no" width="140" v-slot="{row}">
          <bulk-order-link v-if="row.no" :no="row.no"/>
        </el-table-column>
        <el-table-column label="客户单号" width="120" v-slot="{row}">
          <span>{{ row.customerOrderNo + '' + (row.customerOrderItemNo ? '-' + row.customerOrderItemNo : '') }} </span>
        </el-table-column>
        <el-table-column label="款号" prop="styleNo" width="100"/>
        <el-table-column label="品名" prop="productName" width="100"/>
        <el-table-column label="颜色" prop="colors" width="150" :formatter="appGridFormatter.array()"/>
        <el-table-column label="状态" prop="status" width="80" :formatter="appGridFormatter.dict(SysDictionary.BulkOrderStatus)" />
        <el-table-column label="交期" prop="deliveryDate" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
        <el-table-column label="件数" prop="totalQuantity" width="60" align="right" :formatter="appGridFormatter.number()"/>
        <el-table-column label="单价" prop="unitPrice" width="100" v-slot="{row}" align="right">
          <span v-if="row.unitPrice">{{ utils.formatter.money(row.unitPrice, {currency: row.currency}) }}</span>
        </el-table-column>
        <el-table-column label="备注" prop="remark"/>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ orderGrid.selection.length }} 个订单</span>
          <div class="flex gap-2">
            <el-button @click="showOrderSelector = false">取消</el-button>
            <el-button type="primary" @click="handleConfirmOrderSelect" :disabled="orderGrid.selection.length === 0">确定 ({{ orderGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, ref, useTemplateRef, watch} from "vue";
import {Back, Check, Delete, Edit, List, Plan, Refresh} from "@icon-park/vue-next";
import type FactoryMaterialReturnDto from "@/application/model/dto/FactoryMaterialReturnDto.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type FactoryMaterialReturnItemDto from "@/application/model/dto/FactoryMaterialReturnItemDto.ts";
import factoryMaterialReturnApi from "@/application/api/factoryMaterialReturnApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import {get} from "@vueuse/core";
import utils from "@/framework/util/Utils.ts";
import InlineEditor from "@/application/view/common/InlineEditor.vue";
import FactoryMaterialReturnStatus from "@/application/model/enums/FactoryMaterialReturnStatus.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import {SystemFormats} from "@/application/common/const.ts";

const props = defineProps<{
  items: FactoryMaterialReturnItemDto[];
  returnSlipId?: number;
  returnSlip?: FactoryMaterialReturnDto;
}>()

const permissions = {
  add() {
    return (props.returnSlip?.status === FactoryMaterialReturnStatus.DRAFT.name || props.returnSlip?.status === FactoryMaterialReturnStatus.REVOKED.name) && !!props.returnSlipId;
  },
  edit() {
    return props.returnSlip?.status === FactoryMaterialReturnStatus.DRAFT.name || props.returnSlip?.status === FactoryMaterialReturnStatus.REVOKED.name;
  },
  delete(item: FactoryMaterialReturnItemDto) {
    return (props.returnSlip?.status === FactoryMaterialReturnStatus.DRAFT.name || props.returnSlip?.status === FactoryMaterialReturnStatus.REVOKED.name) && !!item.id;
  }
}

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
} = useArrayEditor<FactoryMaterialReturnItemDto>(props.items || [])

watch(() => props.items, (newItems) => {
  initial(newItems || [])
}, {deep: true})

const handleRowDblClick = (row: EditableItem<FactoryMaterialReturnItemDto>) => {
  if (permissions.edit() && !row.isEditing) {
    startEdit(row)
  }
}

const handleActualStockQtyChange = (row: EditableItem<FactoryMaterialReturnItemDto>) => {
  markChanged(row)
}

const handleSaveItems = async () => {
  if (!permissions.edit()) {
    Notifier.messageWarning('核料单已生效，不允许修改')
    return
  }
  if (!props.returnSlipId) {
    Notifier.messageWarning('请先保存核料单')
    return
  }
  const {changed} = getChangedItems()
  if (changed.length === 0) {
    Notifier.messageWarning('没有需要保存的修改')
    return
  }
  try {
    loading.startLoading()
    const saved = await factoryMaterialReturnApi.updateItems(props.returnSlipId, changed)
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
const showOrderSelector = ref(false)
const orderGrid = useDataGrid<BulkOrderDto>()
const orderTable = useTemplateRef<{toggleRowSelection: (row: BulkOrderDto) => void}>('orderTable')

const handleAddOrder = () => {
  if (!permissions.add()) {
    Notifier.messageWarning('核料单已生效，不允许添加订单')
    return
  }
  if (!props.returnSlipId) {
    Notifier.messageWarning('请先保存核料单')
    return
  }
  showOrderSelector.value = true
}

const loadOrdersForSelector = async () => {
  if (!props.returnSlipId) {
    Notifier.messageWarning('请先保存核料单')
    return
  }
  try {
    orderGrid.startLoading()
    const rows = await factoryMaterialReturnApi.listAvailableOrders(props.returnSlipId)
    orderGrid.updateRows(rows || [])
  } catch (error) {
    console.error('加载订单失败:', error)
    Notifier.messageError('加载订单失败')
  } finally {
    orderGrid.finishLoading()
  }
}

const handleOrderRowClick = (row: BulkOrderDto) => {
  get(orderTable)?.toggleRowSelection(row)
}

const handleConfirmOrderSelect = async () => {
  const selectedOrders = orderGrid.selection
  if (selectedOrders.length === 0) {
    Notifier.messageWarning('请选择要添加的订单')
    return
  }

  if (!props.returnSlipId) {
    Notifier.messageWarning('请先保存核料单')
    return
  }

  try {
    loading.startLoading()
    const orderIds = selectedOrders.map(order => order.id!).filter(id => id != null)
    await factoryMaterialReturnApi.addItemsFromOrders(props.returnSlipId, orderIds)
    Notifier.messageSuccess('添加成功')
    showOrderSelector.value = false
    emits('saved')
  }  finally {
    loading.finishLoading()
  }
}

const handleDeleteItem = async (row: FactoryMaterialReturnItemDto) => {
  if (!permissions.delete(row)) {
    Notifier.messageWarning('核料单已生效，不允许删除核料单条目')
    return
  }
  if (!row.id || !props.returnSlipId) {
    return
  }
  await Notifier.messageConfirm('确认删除该核料单条目吗？')
  try {
    loading.startLoading()
    await factoryMaterialReturnApi.removeItem(props.returnSlipId, row.id)
    Notifier.messageSuccess('删除成功')
    emits('saved')
  }  finally {
    loading.finishLoading()
  }
}

watch(() => showOrderSelector.value, (show) => {
  if (show) {
    loadOrdersForSelector()
  } else {
    orderGrid.clear()
  }
})

watch(() => props.items, () => {
  if (showOrderSelector.value) {
    loadOrdersForSelector()
  }
}, {deep: true})
</script>
