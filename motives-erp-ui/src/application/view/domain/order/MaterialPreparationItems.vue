<template>
  <app-panel title="备料明细" :icon="List">
    <template #buttons>
      <div class="space-x-1 inline-block">
        <el-button-group>
          <el-button type="primary" :loading="loading.isLoading" :icon="Save" @click="saveAll()" v-if="isAnyEditing" :disabled="!MaterialPreparationService.canEdit(preparation)">保存全部</el-button>
          <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消修改</el-button>
        </el-button-group>
        <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="handleAddItem()" :disabled="!MaterialPreparationService.canEdit(preparation)">添加</el-button>
      </div>
    </template>
    <el-table :data="editableItems"
              border
              empty-text="暂无明细"
              :row-class-name="getRowClass"
              @row-dblclick="(row:EditableItem<MaterialPreparationItemDto>)=>{ handleStartEdit(row)}"
              native-scrollbar
              cell-class-name="app-rich-cell"
              v-loading="loading.isLoading">
      <el-table-column label="#" width="60" prop="item.id" :formatter="appGridFormatter.onEmpty('新')" fixed="left" v-slot="{row}">
        <span>{{ row.item.id }}</span>
      </el-table-column>
      <el-table-column label="物料" min-width="250" v-slot="{row}" fixed="left">
        <material-cell v-model:material="row.item.material"
                       v-model:materialId="row.item.materialId"
                       show-id
                       show-header
                       show-composition
                       show-supplier-material-no
                       show-price
                       show-color
                       show-spec
                       border
                       :filterCategory="preparation.category"
                       :editable="row.isEditing && MaterialPreparationService.canEdit(preparation)"
                       :useQuickSelect="row.isEditing && MaterialPreparationService.canEdit(preparation)"
                       @select="(mat: MaterialDto)=>handleSelectMat(row, mat)"/>
      </el-table-column>
      <el-table-column label="供应商" min-width="200" v-slot="{row}">
        <supplier-cell :supplier="row.item.supplier"/>
      </el-table-column>
      <el-table-column label="数量" width="150" v-slot="{row}">
        <inline-editor :is-editing="row.isEditing && MaterialPreparationService.canEdit(preparation)"
                       type="number"
                       v-model="row.item.quantity"
                       @change="markChanged(row)"
                       :precision="2"/>
      </el-table-column>
      <el-table-column label="备注" min-width="200" v-slot="{row}">
        <inline-editor :is-editing="row.isEditing && MaterialPreparationService.canEdit(preparation)"
                       type="textarea"
                       v-model="row.item.remark"
                       @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" v-slot="{row}" fixed="right" v-if="MaterialPreparationService.canEdit(preparation)">
        <app-array-editor-state :item="row"/>
        <div>&nbsp;</div>
        <el-button-group v-if="!isAnyEditing">
          <el-button type="warning" :icon="Delete" @click="handleDeleteItem(row)" :disabled="row.isEditing"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, watch} from "vue";
import {Back, Delete, List, Plus, Save} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type MaterialPreparationDto from "@/application/model/dto/MaterialPreparationDto.ts";
import type MaterialPreparationItemDto from "@/application/model/dto/MaterialPreparationItemDto.ts";
import materialPreparationApi from "@/application/api/materialPreparationApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import MaterialPreparationService from "@/application/service/MaterialPreparationService.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import InlineEditor from "@/application/view/common/InlineEditor.vue";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import XEUtils from "xe-utils/ctor";

const props = defineProps<{
  preparation: MaterialPreparationDto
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
} = useArrayEditor<MaterialPreparationItemDto>(props.preparation.items || [])

watch(() => props.preparation.items, (newItems) => {
  initial(newItems || [])
}, {deep: true})

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对备料明细有更改未保存，您确认要取消编辑吗？')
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
          await materialPreparationApi.deleteItem(props.preparation.id!, item.id!)
        }
      }
    }

    if (changed.length > 0) {
      for (const item of changed) {
        const itemToSave = {
          ...item,
          quantity: typeof item.quantity === 'string' ? parseFloat(item.quantity) || 0 : item.quantity
        }
        await materialPreparationApi.saveItem(props.preparation.id!, itemToSave)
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

const handleStartEdit = (row: EditableItem<MaterialPreparationItemDto>) => {
  if (!MaterialPreparationService.canEdit(props.preparation)) {
    return;
  }
  startEdit(row)
}

const handleAddItem = () => {
  addItem({
    category: props.preparation.category,
    quantity: 0
  } as MaterialPreparationItemDto)
}

const handleSelectMat = (row: EditableItem<MaterialPreparationItemDto>, mat: MaterialDto) => {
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

const handleDeleteItem = async (row: EditableItem<MaterialPreparationItemDto>) => {
  if (!row.item.id) {
    deleteItem(row)
    return
  }
  try {
    await Notifier.messageConfirm('您确定要删除该明细吗？')
    loading.startLoading()
    await materialPreparationApi.deleteItem(props.preparation.id!, row.item.id!)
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

const getRowClass = ({row}: { row: EditableItem<MaterialPreparationItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>
