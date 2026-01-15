<template>
  <app-panel :icon="List">
    <template #title>
      <span>核料单条目</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="handleSaveItems" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && permissions.edit()">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="handleCancelEdit" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddInventory()" :disabled="!permissions.add()">添加库存</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无核料单条目"  row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="库存ID" prop="item.inventoryId" width="120" align="right"/>
      <el-table-column label="物料" prop="item.material.name" width="150"/>
      <el-table-column label="供应商" prop="item.supplier.shortName" width="150"/>
      <el-table-column label="当前库存数量" prop="item.currentStockQty" width="120" align="right" :formatter="appGridFormatter.number(0)"/>
      <el-table-column label="生产使用数量" width="120" v-slot="{row}" align="right">
        <inline-editor v-if="row.isEditing && permissions.edit()" v-model="row.item.productionUseQty" type="number" :is-editing="row.isEditing && permissions.edit()" @change="handleProductionUseQtyChange(row)"/>
        <span v-else>{{ row.item.productionUseQty != null ? utils.formatter.number(row.item.productionUseQty) : '-' }}</span>
      </el-table-column>
      <el-table-column label="余料数量" width="120" v-slot="{row}" align="right">
        <inline-editor v-if="row.isEditing && permissions.edit()" v-model="row.item.remainderQty" type="number" :is-editing="row.isEditing && permissions.edit()" @change="handleRemainderQtyChange(row)"/>
        <span v-else>{{ row.item.remainderQty != null ? utils.formatter.number(row.item.remainderQty) : '-' }}</span>
      </el-table-column>
      <el-table-column label="实际库存数量" width="120" v-slot="{row}" align="right">
        <inline-editor v-if="row.isEditing && permissions.edit()" v-model="row.item.actualStockQty" type="number" :is-editing="row.isEditing && permissions.edit()" @change="markChanged(row)"/>
        <span v-else>{{ row.item.actualStockQty != null ? utils.formatter.number(row.item.actualStockQty) : '-' }}</span>
      </el-table-column>
      <el-table-column label="余料占比" prop="item.remainderRatio" width="100" align="right" v-slot="{row}">
        <span v-if="row.item.remainderRatio != null">{{ utils.formatter.number(row.item.remainderRatio, {digits: 2}) }}%</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="备注" prop="item.remark" min-width="200">
        <template v-slot="{row}">
          <inline-editor v-if="row.isEditing && permissions.edit()" v-model="row.item.remark" type="textarea" :is-editing="row.isEditing && permissions.edit()" @change="markChanged(row)"/>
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

    <el-dialog v-model="showInventorySelector" title="选择库存" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4">
        <el-button type="primary" :icon="Refresh" @click="loadInventoriesForSelector" :loading="inventoryGrid.isLoading">刷新</el-button>
      </div>
      <el-table row-key="id" ref="inventoryTable" border  :data="inventoryGrid.rows" show-overflow-tooltip empty-text="暂无可选择的库存" @selection-change="(selection: InventoryDto[])=>inventoryGrid.select(selection)" @row-click="handleInventoryRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="ID" prop="id" width="80" />
        <el-table-column label="物料" prop="material.name" width="150"/>
        <el-table-column label="供应商" prop="supplier.shortName" width="150"/>
        <el-table-column label="工厂" prop="factory.name" width="150"/>
        <el-table-column label="可用数量" prop="availableQty" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.InventoryStatus)" align="center" label="状态" prop="status" width="100"/>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ inventoryGrid.selection.length }} 个库存</span>
          <div class="flex gap-2">
            <el-button @click="showInventorySelector = false">取消</el-button>
            <el-button type="primary" @click="handleConfirmInventorySelect" :disabled="inventoryGrid.selection.length === 0">确定 ({{ inventoryGrid.selection.length }})</el-button>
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
import type InventoryDto from "@/application/model/dto/InventoryDto.ts";
import {get} from "@vueuse/core";
import utils from "@/framework/util/Utils.ts";
import InlineEditor from "@/application/view/common/InlineEditor.vue";
import FactoryMaterialReturnStatus from "@/application/model/enums/FactoryMaterialReturnStatus.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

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

const handleProductionUseQtyChange = (row: EditableItem<FactoryMaterialReturnItemDto>) => {
  markChanged(row)
  calculateRemainderRatio(row)
}

const handleRemainderQtyChange = (row: EditableItem<FactoryMaterialReturnItemDto>) => {
  markChanged(row)
  calculateRemainderRatio(row)
}

const calculateRemainderRatio = (row: EditableItem<FactoryMaterialReturnItemDto>) => {
  const currentStockQty = row.item.currentStockQty
  const remainderQty = row.item.remainderQty
  if (currentStockQty != null && currentStockQty > 0 && remainderQty != null) {
    row.item.remainderRatio = Math.round((remainderQty / currentStockQty) * 10000) / 100
  } else {
    row.item.remainderRatio = undefined
  }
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
const showInventorySelector = ref(false)
const inventoryGrid = useDataGrid<InventoryDto>()
const inventoryTable = useTemplateRef<{toggleRowSelection: (row: InventoryDto) => void}>('inventoryTable')

const handleAddInventory = () => {
  if (!permissions.add()) {
    Notifier.messageWarning('核料单已生效，不允许添加库存')
    return
  }
  if (!props.returnSlipId) {
    Notifier.messageWarning('请先保存核料单')
    return
  }
  showInventorySelector.value = true
}

const loadInventoriesForSelector = async () => {
  if (!props.returnSlipId) {
    Notifier.messageWarning('请先保存核料单')
    return
  }
  try {
    inventoryGrid.startLoading()
    const rows = await factoryMaterialReturnApi.queryAvailableInventories(props.returnSlipId)
    const existingInventoryIds = new Set(
      (props.items || [])
        .map((item: FactoryMaterialReturnItemDto) => item.inventoryId)
        .filter((id: number | undefined): id is number => id != null)
    )
    const filteredRows = (rows || []).filter(inventory => {
      return inventory.id == null || !existingInventoryIds.has(inventory.id)
    })
    inventoryGrid.updateRows(filteredRows)
  } catch (error) {
    console.error('加载库存失败:', error)
    Notifier.messageError('加载库存失败')
  } finally {
    inventoryGrid.finishLoading()
  }
}

const handleInventoryRowClick = (row: InventoryDto) => {
  get(inventoryTable)?.toggleRowSelection(row)
}

const handleConfirmInventorySelect = async () => {
  const selectedInventories = inventoryGrid.selection
  if (selectedInventories.length === 0) {
    Notifier.messageWarning('请选择要添加的库存')
    return
  }

  if (!props.returnSlipId) {
    Notifier.messageWarning('请先保存核料单')
    return
  }

  try {
    loading.startLoading()
    const inventoryIds = selectedInventories.map(inventory => inventory.id!).filter(id => id != null)
    await factoryMaterialReturnApi.addItemsFromInventories(props.returnSlipId, inventoryIds)
    Notifier.messageSuccess('添加成功')
    showInventorySelector.value = false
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

watch(() => showInventorySelector.value, (show) => {
  if (show) {
    loadInventoriesForSelector()
  } else {
    inventoryGrid.clear()
  }
})

watch(() => props.items, () => {
  if (showInventorySelector.value) {
    loadInventoriesForSelector()
  }
}, {deep: true})
</script>
