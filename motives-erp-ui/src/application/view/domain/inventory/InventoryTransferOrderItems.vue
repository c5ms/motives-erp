<template>
  <app-panel :icon="List" title="调拨明细">
    <template #buttons>
      <div class="space-x-1 inline-block">
        <el-button-group>
          <el-button v-if="isAnyEditing" :disabled="!InventoryTransferOrderService.canEdit(transfer)" :icon="Save" :loading="loading.isLoading" type="primary" @click="saveAll()">保存全部</el-button>
          <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消修改</el-button>
        </el-button-group>
        <el-button :disabled="!InventoryTransferOrderService.canEdit(transfer)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAddInventory()">添加计划</el-button>
      </div>
    </template>
    <el-table v-loading="loading.isLoading"
              :data="editableItems"
              :row-class-name="getRowClass"
              border
              empty-text="暂无明细">
      <el-table-column v-slot="{row}" :formatter="appGridFormatter.onEmpty('新')" fixed="left" label="#" prop="item.id" width="60">
        <span>{{ row.item.id }}</span>
      </el-table-column>
      <el-table-column label="计划ID" prop="item.materialTransferId" width="100" align="left">
        <template #default="{row}">
          <span v-if="row.item.materialTransferId">{{ row.item.materialTransferId }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="客户" v-slot="{row}" min-width="150">
        <customer-cell :customer="row.item.customer" border/>
      </el-table-column>
      <el-table-column label="业务" v-slot="{row}" min-width="260">
        <bulk-order-cell v-if="row.item.bulkOrder" :bulk-order="row.item.bulkOrder" show-biz-type border/>
        <material-preparation-cell v-if="row.item.preparation" :preparation="row.item.preparation" border/>
      </el-table-column>
      <el-table-column label="物料" v-slot="{row}" min-width="180">
        <material-cell v-if="row.item.material" :columns="2" :material="row.item.material" show-main border/>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="调拨数量" width="120" align="right">
        <div class="text-orange-600 font-semibold">
          <span>{{ formatNumber(row.item.quantity) }}</span>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="120">
        <el-button-group v-if="!isAnyEditing">
          <el-button :disabled="!InventoryTransferOrderService.canEdit(transfer) || row.isEditing" :icon="Delete" type="warning" @click="handleDeleteItem(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showInventorySelector" title="选择调拨计划" width="1400px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4 space-y-3">
        <el-form :model="filterParams" inline class="flex flex-wrap gap-3">
          <el-form-item label="调出位置">
            <factory-select-v2 v-model="filterParams.sourceFactoryId" disabled placeholder="请选择调出位置"/>
          </el-form-item>
          <el-form-item label="调入位置">
            <factory-select-v2 v-model="filterParams.targetFactoryId" disabled placeholder="请选择调入位置"/>
          </el-form-item>
          <el-form-item label="物料">
            <material-select-v2 v-model="filterParams.materialId" clearable placeholder="请选择物料" show-detail @select="handleMaterialSelect"/>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="loadMaterialTransfersForSelector" :loading="materialTransferGrid.isLoading">查询</el-button>
            <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <el-table row-key="id" ref="materialTransferTable" border :data="materialTransferGrid.rows" show-overflow-tooltip empty-text="暂无可选择的调拨计划" @selection-change="(selection: MaterialTransferDto[])=>materialTransferGrid.select(selection)" @row-click="handleMaterialTransferRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="计划ID" prop="id" width="80" />
        <el-table-column label="库存ID" prop="inventoryId" width="100" align="left">
          <template #default="{row}">
            <span v-if="row.inventoryId">{{ row.inventoryId }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="客户" v-slot="{row}" min-width="150">
          <customer-cell :customer="row.customer" border/>
        </el-table-column>
        <el-table-column label="业务" v-slot="{row}" min-width="260">
          <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border/>
          <material-preparation-cell v-if="row.preparation" :preparation="row.preparation" border/>
        </el-table-column>
        <el-table-column label="物料" min-width="180">
          <template #default="{row}">
            <material-cell v-if="row.material" :material="row.material" show-main border/>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="调拨数量" width="120" v-slot="{row}" align="right">
          <span class="text-orange-600 font-semibold">{{ formatNumber(row.transferQty) }}{{ row.material?.baseUnit ? ' ' + unitLabel(row.material.baseUnit) : '' }}</span>
        </el-table-column>
        <el-table-column label="调出位置" v-slot="{row}" min-width="150">
          <div v-if="row.locationType === InventoryLocationType.FACTORY.name && row.inventorySourceFactory">
            <factory-cell :factory="row.inventorySourceFactory" show-biz-type border/>
          </div>
          <div v-else-if="row.originalFactory">
            <factory-cell :factory="row.originalFactory" show-biz-type border/>
          </div>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="调入位置" v-slot="{row}" min-width="150">
          <div v-if="row.targetLocationType === InventoryLocationType.FACTORY.name && row.inventoryTargetFactory">
            <factory-cell :factory="row.inventoryTargetFactory" show-biz-type border/>
          </div>
          <div v-else-if="row.receiveFactory">
            <factory-cell :factory="row.receiveFactory" show-biz-type border/>
          </div>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
      </el-table>
      <div class="mt-4 flex justify-end">
        <el-pagination
          v-model:current-page="materialTransferGrid.page.curr"
          v-model:page-size="materialTransferGrid.page.size"
          :total="materialTransferGrid.total || 0"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadMaterialTransfersForSelector"
          @current-change="loadMaterialTransfersForSelector"
        />
      </div>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ materialTransferGrid.selection.length }} 个调拨计划</span>
          <div class="flex gap-2">
            <el-button @click="showInventorySelector = false">取消</el-button>
            <el-button type="primary" @click="handleConfirmMaterialTransferSelect" :disabled="materialTransferGrid.selection.length === 0">确定 ({{ materialTransferGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import {watch, ref, useTemplateRef, nextTick} from "vue";
import {Back, Delete, List, Plus, Refresh, Save, Search} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type InventoryTransferOrderDto from "@/application/model/dto/InventoryTransferOrderDto";
import type InventoryTransferOrderItemDto from "@/application/model/dto/InventoryTransferOrderItemDto";
import inventoryTransferOrderApi from "@/application/api/inventoryTransferOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import InventoryTransferOrderService from "@/application/service/InventoryTransferOrderService.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import InventoryCell from "@/application/view/support/cell/InventoryCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import CustomerCell from "@/application/view/support/cell/CustomerCell.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialPreparationCell from "@/application/view/support/cell/MaterialPreparationCell.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import MaterialSelectV2 from "@/application/view/support/select/MaterialSelectV2.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type InventoryDto from "@/application/model/dto/InventoryDto";
import inventoryApi from "@/application/api/inventoryApi.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import materialTransferApi from "@/application/api/materialTransferApi.ts";
import type MaterialTransferDto from "@/application/model/dto/MaterialTransferDto";
import type MaterialTransferQuery from "@/application/model/query/MaterialTransferQuery.ts";
import {SystemFormats} from "@/application/common/const.ts";
import InventoryLocationType from "@/application/model/enums/InventoryLocationType.ts";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";

const props = defineProps<{
  transfer: InventoryTransferOrderDto
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])

const showInventorySelector = ref(false)
const materialTransferGrid = useDataGrid<MaterialTransferDto>()
const materialTransferTable = useTemplateRef<{ toggleRowSelection: (row: MaterialTransferDto, selected?: boolean) => void }>('materialTransferTable')
const selectedMaterial = ref<MaterialVo | null>(null)

// 筛选参数
const filterParams = ref<{
  sourceFactoryId?: number | null
  targetFactoryId?: number | null
  materialId?: number | null
}>({
  sourceFactoryId: null,
  targetFactoryId: null,
  materialId: null
})

const {
  markChanged,
  startEdit,
  endEdit,
  addItem,
  deleteItem,
  getChangedItems,
  merge,
  restore,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<InventoryTransferOrderItemDto>(props.transfer.items || [])

watch(() => props.transfer.items, (newItems) => {
  initial(newItems || [])
}, {deep: true})

const formatNumber = (value?: number | null) => {
  if (value == null) {
    return "-";
  }
  return utils.formatter.number(value, {digits: 2});
};

const unitLabel = (code?: string | null) => {
  if (!code) {
    return ''
  }
  return BizDictionary.MaterialUnit.findLabel(code) || code
}

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对调拨明细有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()
    const {deleted, changed} = getChangedItems()

    // 保存整个调拨单（包含所有 items）
    const transferToSave = {
      ...props.transfer,
      items: changed
    }

    await inventoryTransferOrderApi.save(transferToSave)

    emits('saved')
    merge()
    Notifier.messageSuccess("明细已保存")
  } catch (e) {
    console.error('保存明细失败:', e)
    Notifier.messageError("保存失败: " + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}

const handleStartEdit = (row: EditableItem<InventoryTransferOrderItemDto>) => {
  if (!InventoryTransferOrderService.canEdit(props.transfer)) {
    return;
  }
  startEdit(row)
}

const handleAddInventory = () => {
  if (!InventoryTransferOrderService.canEdit(props.transfer)) {
    return;
  }
  // 初始化筛选参数，使用调拨单的调出位置和调入位置作为默认值
  filterParams.value = {
    sourceFactoryId: props.transfer.sourceFactoryId || null,
    targetFactoryId: props.transfer.targetFactoryId || null,
    materialId: null
  }
  showInventorySelector.value = true
  loadMaterialTransfersForSelector()
}

const handleMaterialSelect = (material: MaterialDto | null) => {
  if (!material) {
    selectedMaterial.value = null
    return
  }
  // 转换 MaterialDto 到 MaterialVo
  selectedMaterial.value = {
    ...material,
    type: material.type?.toString()
  } as MaterialVo
}

const resetFilter = () => {
  filterParams.value = {
    sourceFactoryId: props.transfer.sourceFactoryId || null,
    targetFactoryId: props.transfer.targetFactoryId || null,
    materialId: null
  }
  selectedMaterial.value = null
  loadMaterialTransfersForSelector()
}

const loadMaterialTransfersForSelector = async () => {
  try {
    materialTransferGrid.startLoading()
    const query: MaterialTransferQuery = {
      sourceFactoryId: filterParams.value.sourceFactoryId || undefined,
      targetFactoryId: filterParams.value.targetFactoryId || undefined,
      materialId: filterParams.value.materialId || undefined
    }
    // 使用专用接口查询未关联调拨单的计划
    const result = await materialTransferApi.queryAvailableForTransferOrder(query, materialTransferGrid.pagination)
    materialTransferGrid.updatePage(result)
    
    // 恢复之前选中的行的复选框状态
    await nextTick()
    const table = materialTransferTable.value
    if (table && materialTransferGrid.selection.length > 0) {
      materialTransferGrid.rows.forEach(row => {
        const isSelected = materialTransferGrid.selection.some(item => item.id === row.id)
        if (isSelected) {
          table.toggleRowSelection(row, true)
        }
      })
    }
  } catch (e) {
    console.error('加载调拨计划失败:', e)
    Notifier.messageError("加载调拨计划失败: " + (e as Error).message)
  } finally {
    materialTransferGrid.finishLoading()
  }
}

const handleMaterialTransferRowClick = (row: MaterialTransferDto) => {
  // 切换选中状态 - 通过 toggleRowSelection 触发 @selection-change 事件来更新 selection
  const table = materialTransferTable.value
  if (table) {
    const isSelected = materialTransferGrid.selection.some(item => item.id === row.id)
    table.toggleRowSelection(row, !isSelected)
  }
}

const handleConfirmMaterialTransferSelect = async () => {
  if (materialTransferGrid.selection.length === 0) {
    Notifier.messageWarning('请至少选择一个调拨计划')
    return
  }

  if (!props.transfer.id) {
    Notifier.messageError('调拨单ID不存在，无法保存明细')
    return
  }

  try {
    loading.startLoading()

    // 构建要保存的计划ID列表
    const materialTransferIds: number[] = []

    for (const materialTransfer of materialTransferGrid.selection) {
      // 检查是否已经存在（通过 materialTransferId）
      if (!materialTransfer.id) {
        Notifier.messageWarning(`调拨计划 ID 不存在`)
        continue
      }
      
      const exists = editableItems.some((item: EditableItem<InventoryTransferOrderItemDto>) => item.item.materialTransferId === materialTransfer.id)
      if (exists) {
        continue
      }

      materialTransferIds.push(materialTransfer.id)
    }

    if (materialTransferIds.length === 0) {
      Notifier.messageWarning('没有可添加的调拨明细')
      showInventorySelector.value = false
      materialTransferGrid.select([])
      return
    }

    // 调用 saveItems 接口保存，传递计划ID列表
    await inventoryTransferOrderApi.saveItems(props.transfer.id, materialTransferIds)

    // 触发 saved 事件，让父组件刷新数据
    emits('saved')
    
    Notifier.messageSuccess(`成功添加 ${materialTransferIds.length} 条调拨明细`)
    showInventorySelector.value = false
    materialTransferGrid.select([])
  } catch (e) {
    console.error('保存调拨明细失败:', e)
    Notifier.messageError("保存失败: " + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}

const handleDeleteItem = async (row: EditableItem<InventoryTransferOrderItemDto>) => {
  if (!props.transfer.id) {
    Notifier.messageError('调拨单ID不存在，无法删除明细')
    return
  }

  if (!row.item.id) {
    // 如果是新添加的、还没有保存的item，直接删除
    deleteItem(row)
    return
  }

  try {
    await Notifier.messageConfirm('您确定要删除该明细吗？')
    loading.startLoading()
    
    // 调用 deleteItems 接口，传递明细项记录ID
    await inventoryTransferOrderApi.deleteItems(props.transfer.id, [row.item.id])
    
    deleteItem(row)
    merge()
    emits('saved')
    Notifier.messageSuccess("明细已删除")
  } catch (e) {
    console.error('删除明细失败:', e)
  } finally {
    loading.finishLoading()
  }
}

const getRowClass = ({row}: { row: EditableItem<InventoryTransferOrderItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>
