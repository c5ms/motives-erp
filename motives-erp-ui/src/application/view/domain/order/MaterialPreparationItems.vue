<template>
  <app-panel title="备料明细" :icon="List">
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="handleAddItem()" :disabled="!MaterialPreparationService.canEdit(preparation)">添加</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无明细" v-loading="loading.isLoading">
      <el-table-column label="#" width="60" prop="id" :formatter="appGridFormatter.onEmpty('新')" fixed="left" v-slot="{row}">
        <span>{{ row.id }}</span>
      </el-table-column>
      <el-table-column label="物料" min-width="220" v-slot="{row}" fixed="left">
        <material-cell :material="row.material" show-composition />
      </el-table-column>
      <el-table-column label="供应商" min-width="180" v-slot="{row}">
        <supplier-cell :supplier="row.supplier"/>
      </el-table-column>
      <el-table-column label="颜色" min-width="120" v-slot="{row}">
        {{ row.color || '-' }}
      </el-table-column>
      <el-table-column label="尺码" min-width="120" v-slot="{row}" v-if="preparation.category === MaterialCategory.ACCESSORY.name">
        {{ row.size || '-' }}
      </el-table-column>
      <el-table-column label="数量" width="150" v-slot="{row}">
        {{ row.quantity || '-' }}
      </el-table-column>
      <el-table-column label="备注" min-width="200" v-slot="{row}">
        <div class="line-clamp-3">{{ row.remark || '-' }}</div>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" v-slot="{row,$index}" fixed="right" v-if="MaterialPreparationService.canEdit(preparation)">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="handleEditItem(row)"></el-button>
          <el-button type="primary" :icon="Copy" @click="handleCopyItem(row)"></el-button>
          <el-button type="warning" :icon="Delete" @click="handleDeleteItem(row)"></el-button>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>

  <app-editor-window :editor="itemEditor" height="600px" title="备料明细" width="800px">
    <app-editor-view :editor="itemEditor" show-logs @save="saveItem">
      <template #buttons>
        <el-button :icon="Save" :loading="itemEditor.isLoading" @click="saveItem(itemEditor.data)">保存</el-button>
      </template>

      <template #default>
        <div class="p-2 space-y-2">
          <el-form ref="itemForm" :model="itemEditor.data" class="px-4" label-width="8em" @submit.prevent>
            <el-form-item :rules="[{required:true,message:'物料必填'}]" label="物料" prop="materialId">
              <material-select-v2 v-model="itemEditor.data.materialId" :category="preparation.category" @change="handleSelectMaterial"/>
            </el-form-item>
            <el-form-item label="颜色" prop="color">
              <el-input v-model.trim="itemEditor.data.color" clearable maxlength="100"/>
            </el-form-item>
            <el-form-item label="尺码" prop="size" v-if="preparation.category === MaterialCategory.ACCESSORY.name">
              <el-input v-model.trim="itemEditor.data.size" clearable maxlength="100"/>
            </el-form-item>
            <el-form-item :rules="[{required:true,message:'数量必填且必须大于0',validator:validateQuantity}]" label="数量" prop="quantity">
              <el-input type="number" v-model="itemEditor.data.quantity" clearable/>
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model.trim="itemEditor.data.remark" :rows="3" clearable maxlength="500" type="textarea"/>
            </el-form-item>
          </el-form>
        </div>
      </template>
    </app-editor-view>
  </app-editor-window>
</template>

<script setup lang="ts">
import {computed, useTemplateRef} from "vue";
import {Copy, Delete, Edit, List, Plus, Save} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPanel from "@/framework/component/AppPanel.vue";
import type MaterialPreparationDto from "@/application/model/dto/MaterialPreparationDto.ts";
import type MaterialPreparationItemDto from "@/application/model/dto/MaterialPreparationItemDto.ts";
import materialPreparationApi from "@/application/api/materialPreparationApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import XEUtils from "xe-utils/ctor";
import MaterialPreparationService from "@/application/service/MaterialPreparationService.ts";
import MaterialSelect from "@/application/view/support/select/MaterialSelect.vue";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import {vMaska} from "maska/vue"
import MaterialSelectV2 from "@/application/view/support/select/MaterialSelectV2.vue";

const props = defineProps<{
  preparation: MaterialPreparationDto
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])

const items = computed(() => props.preparation.items || [])

const itemEditor = useDataEditor<MaterialPreparationItemDto>()
const itemForm = useTemplateRef<FormInstance>('itemForm')

const validateQuantity = (_rule: any, value: any, callback: any) => {
  if (value == null || value === '' || value <= 0) {
    callback(new Error('数量必填且必须大于0'))
  } else {
    callback()
  }
}

const handleAddItem = () => {
  itemEditor.edit({
    category: props.preparation.category,
    quantity: 0
  } as MaterialPreparationItemDto)
}

const handleEditItem = (item: MaterialPreparationItemDto) => {
  itemEditor.edit(item)
}

const handleCopyItem = (item: MaterialPreparationItemDto) => {
  const cloned = XEUtils.clone(item, true) as MaterialPreparationItemDto
  delete cloned.id
  itemEditor.edit(cloned)
}

const handleDeleteItem = async (item: MaterialPreparationItemDto) => {
  if (!item.id) {
    return
  }
  await Notifier.messageConfirm('您确定要删除该明细吗？')
  try {
    loading.startLoading()
    await materialPreparationApi.deleteItem(props.preparation.id!, item.id!)
    emits('saved')
    Notifier.messageSuccess("明细已删除")
  } catch (e) {
    console.error('删除明细失败:', e)
    Notifier.messageError("删除失败: " + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}

const handleSelectMaterial = (mat: MaterialDto) => {
  itemEditor.data.material = mat as any
  itemEditor.data.materialId = mat.id
  if (mat.supplier) {
    itemEditor.data.supplier = mat.supplier
    itemEditor.data.supplierId = mat.supplier.id
  } else {
    itemEditor.data.supplier = undefined
    itemEditor.data.supplierId = undefined
  }
}

const saveItem = async (item: MaterialPreparationItemDto) => {
  await itemForm.value?.validate()
  try {
    itemEditor.startWriting()
    const itemToSave = {
      ...item,
      quantity: typeof item.quantity === 'string' ? parseFloat(item.quantity) || 0 : item.quantity
    }
    const savedItem = await materialPreparationApi.saveItem(props.preparation.id!, itemToSave)
    itemEditor.merge(savedItem)
    itemEditor.addSuccess("明细已保存")
    emits('saved')
    Notifier.messageSuccess("明细已保存")
  } catch (e) {
    itemEditor.addError(e as Error)
  } finally {
    itemEditor.finishWriting()
  }
}
</script>
