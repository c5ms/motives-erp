<template>
  <app-panel :icon="List" title="采购明细">
    <template #buttons>
      <div class="space-x-1 inline-block">
        <el-button-group>
          <el-button v-if="isAnyEditing" :disabled="!MaterialPurchaseOrderService.canEdit(order)" :icon="Save" :loading="loading.isLoading" type="primary" @click="saveAll()">保存全部</el-button>
          <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消修改</el-button>
        </el-button-group>
        <el-button :disabled="!MaterialPurchaseOrderService.canEdit(order)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAddItem()">添加</el-button>
      </div>
    </template>
    <el-table v-loading="loading.isLoading"
              :data="editableItems"
              :row-class-name="getRowClass"
              border
              empty-text="暂无明细"
              @row-dblclick="(row:EditableItem<MaterialPurchaseOrderItemDto>)=>{ handleStartEdit(row)}">
      <el-table-column v-slot="{row}" :formatter="appGridFormatter.onEmpty('新')" fixed="left" label="#" prop="item.id" width="60">
        <span>{{ row.item.id }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" fixed="left" label="物料" min-width="320">
        <material-cell v-model:material="row.item.material"
                       v-model:materialId="row.item.materialId"
                       :editable="row.isEditing && MaterialPurchaseOrderService.canEdit(order)"
                       :filterCategory="order.category"
                       border
                       :columns="4"
                       show-main
                       show-others
                       @select="(mat: MaterialDto|null)=>handleSelectMat(row, mat!)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="供应商" min-width="200">
        <supplier-cell :supplier="row.item.supplier" border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="数量" width="150">
        <rich-cell-editor v-model="row.item.quantity"
                          :is-editing="row.isEditing && MaterialPurchaseOrderService.canEdit(order)"
                          :precision="2"
                          type="number"
                          @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="备注" min-width="200">
        <div class=" h-18">
          <rich-cell-editor v-model="row.item.remark"
                            :is-editing="row.isEditing && MaterialPurchaseOrderService.canEdit(order)"
                            type="textarea"
                            @change="markChanged(row)"/>
        </div>
      </el-table-column>
      <el-table-column v-if="MaterialPurchaseOrderService.canEdit(order)" v-slot="{row}" align="center" fixed="right" label="操作" width="130">
        <app-array-editor-state :item="row"/>
        <div>&nbsp;</div>
        <el-button-group v-if="!isAnyEditing">
          <el-button :disabled="row.isEditing" :icon="Delete" type="warning" @click="handleDeleteItem(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {watch} from "vue";
import {Back, Delete, List, Plus, Save} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type { materialPurchaseOrderDto } from "@/application/model/dto/MaterialPurchaseOrderDto"
import type { MaterialPurchaseOrderItemDto } from "@/application/model/dto/MaterialPurchaseOrderItemDto"
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import MaterialPurchaseOrderService from "@/application/service/MaterialPurchaseOrderService.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type { MaterialDto } from "@/application/model/dto/MaterialDto"
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";

const props = defineProps<{
  order: materialPurchaseOrderDto
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])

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
} = useArrayEditor<MaterialPurchaseOrderItemDto>(props.order.items || [])

watch(() => props.order.items, (newItems) => {
  initial(newItems || [])
}, {deep: true})

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对采购明细有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()
    const {deleted, changed} = getChangedItems()

    if (deleted.length > 0) {
      for (const item of deleted) {
        if (item.id) {
          await materialPurchaseOrderApi.deleteItem(props.order.id!, item.id!)
        }
      }
    }

    if (changed.length > 0) {
      for (const item of changed) {
        const itemToSave = {
          ...item,
          quantity: typeof item.quantity === 'string' ? parseFloat(item.quantity) || 0 : item.quantity
        }
        await materialPurchaseOrderApi.saveItem(props.order.id!, itemToSave)
      }
    }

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

const handleStartEdit = (row: EditableItem<MaterialPurchaseOrderItemDto>) => {
  if (!MaterialPurchaseOrderService.canEdit(props.order)) {
    return;
  }
  startEdit(row)
}

const handleAddItem = () => {
  addItem({
    category: props.order.category,
    quantity: 0
  } as MaterialPurchaseOrderItemDto)
}

const handleSelectMat = (row: EditableItem<MaterialPurchaseOrderItemDto>, mat: MaterialDto) => {
  row.item.material = mat as any
  row.item.materialId = mat.id
  if (mat.supplier) {
    row.item.supplier = mat.supplier
    row.item.supplierId = mat.supplier.id
  } else {
    row.item.supplier = undefined
    row.item.supplierId = undefined
  }
  markChanged(row)
}

const handleDeleteItem = async (row: EditableItem<MaterialPurchaseOrderItemDto>) => {
  if (!row.item.id) {
    deleteItem(row)
    return
  }
  try {
    await Notifier.messageConfirm('您确定要删除该明细吗？')
    loading.startLoading()
    await materialPurchaseOrderApi.deleteItem(props.order.id!, row.item.id!)
    deleteItem(row)
    merge()
    emits('saved')
    Notifier.messageSuccess("明细已删除")
  } catch (e) {
    console.error('删除明细失败:', e)
    Notifier.messageError("删除失败: " + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}

const getRowClass = ({row}: { row: EditableItem<MaterialPurchaseOrderItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>
