<template>
  <app-panel :icon="List" title="物料预算">
    <template #buttons>
      <div class="space-x-1 inline-block">
        <el-button-group>
          <el-button v-if="isAnyEditing" :icon="Save" :loading="loading.isLoading" type="success" @click="saveAll()">保存全部</el-button>
          <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消修改</el-button>
        </el-button-group>
        <el-button-group>
          <el-button :disabled="!BulkBudgetService.canEdit(props.budget)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addFabric()">添加面料</el-button>
          <el-button :disabled="!BulkBudgetService.canEdit(props.budget)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addAccessory()">添加辅料</el-button>
        </el-button-group>
      </div>
    </template>
    <el-table :data="editableItems"
              :row-class-name="getRowClass"
              border
              empty-text="暂无物料项目"
              height="100%"
              @row-dblclick="(row:EditableItem<BulkBudgetMaterialDto>)=>{ handleStartEdit(row)}">
      <el-table-column v-slot="{row}" fixed="left" label="ID" width="60">
        <span class="text-xs text-gray-500">{{ row.item.id || '新' }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" fixed="left" label="物料类型" width="100">
        <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.item.category" plain/>
      </el-table-column>
      <el-table-column v-slot="{row}" fixed="right" label="操作" width="100">
        <div v-if="BulkBudgetService.canEdit(props.budget)">
          <el-button :disabled="isAnyEditing && !row.isEditing" size="small" type="danger" @click="handleDeleteItem(row)">删除</el-button>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" label="部位" width="100">
        <rich-cell-editor v-model="row.item.part"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="用料名称" width="150">
        <rich-cell-editor v-model="row.item.name"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料品号" width="150">
        <rich-cell-editor v-model="row.item.materialCode"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料品名" width="150">
        <rich-cell-editor v-model="row.item.materialName"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料颜色" width="100">
        <rich-cell-editor v-model="row.item.materialColor"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料规格" width="150">
        <rich-cell-editor v-model="row.item.materialSpecification"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="使用单位" width="80">
        <rich-cell-editor v-model="row.item.useUnit"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="预算单耗" width="80">
        <rich-cell-editor v-model="row.item.consumption"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         :precision="8"
                         type="number"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="转换比率" width="80">
        <rich-cell-editor v-model="row.item.conversionRate"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         :precision="8"
                         type="number"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="采购单价" width="80">
        <rich-cell-editor v-model="row.item.purchasePrice"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         :precision="8"
                         type="number"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="采购币种" width="100">
        <rich-cell-editor v-model="row.item.purchaseCurrency"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         type="select"
                         :options="[{label: '美元', value: 'USD'}, {label: '人民币', value: 'CNY'}]"
                         @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="去税金额（人民币）" width="120">
        <span class="font-semibold text-orange-600">{{ row.item.amountExcludingTax != null ? Utils.formatter.money(row.item.amountExcludingTax,{ digits:4}) : '-' }}</span>
      </el-table-column>
<!--      <el-table-column v-slot="{row}" label="含税金额（RMB）" width="120">-->
<!--        <span class="font-semibold text-green-600">{{ row.item.amountIncludingTax != null ? Utils.formatter.money(row.item.amountIncludingTax,{ digits:4}) : '-' }}</span>-->
<!--      </el-table-column>-->
      <el-table-column v-slot="{row}" label="去税金额（美元）" width="120">
        <span class="font-semibold text-blue-600">{{ row.item.usdAmountExcludingTax != null ? Utils.formatter.money(row.item.usdAmountExcludingTax,{ digits:4}) : '-' }}</span>
      </el-table-column>
<!--      <el-table-column v-slot="{row}" label="含税金额（USD）" width="120">-->
<!--        <span class="font-semibold text-purple-600">{{ row.item.usdAmountIncludingTax != null ? Utils.formatter.money(row.item.usdAmountIncludingTax,{ digits:4}) : '-' }}</span>-->
<!--      </el-table-column>-->
      <el-table-column v-slot="{row}" label="备注" width="200">
        <rich-cell-editor v-model="row.item.remark"
                         :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                         type="textarea"
                         @change="markChanged(row)"/>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {List, Save, Back, Plus, Check, Edit, Delete} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type BulkBudgetDto from "@/application/model/dto/BulkBudgetDto.ts";
import type BulkBudgetMaterialDto from "@/application/model/dto/BulkBudgetMaterialDto.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import Utils from "@/framework/util/Utils.ts";
import {watch} from "vue";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import bulkBudgetApi from "@/application/api/bulkBudgetApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import BulkBudgetService from "@/application/service/BulkBudgetService.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import XEUtils from "xe-utils";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import TechnicManualService from "@/application/service/TechnicManualService.ts";
import AppToolbar from "@/framework/component/AppToolbar.vue";

const props = defineProps<{
  budget: BulkBudgetDto
}>()

const emits = defineEmits(['materials-changed'])

const loading = useLoading()

const {
  markChanged,
  startEdit,
  addItem,
  deleteItem,
  getChangedItems,
  merge,
  restore,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<BulkBudgetMaterialDto>(props.budget.materials || [])

watch(() => props.budget.materials, (newMaterials) => {
  if (newMaterials) {
    initial(newMaterials)
  }
}, {deep: true})

const getRowClass = ({row}: {row: EditableItem<BulkBudgetMaterialDto>}) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const handleStartEdit = (row: EditableItem<BulkBudgetMaterialDto>) => {
  if (BulkBudgetService.canEdit(props.budget)) {
    startEdit(row)
  }
}

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对物料预算有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()
    const {changed} = getChangedItems()

    if (changed.length > 0) {
      const saved = await bulkBudgetApi.saveMaterials(props.budget.id!, changed)
      XEUtils.merge(changed, saved)
    }

    merge()
    Notifier.messageSuccess("物料预算已保存")
    emits('materials-changed')
  } catch (e) {
    console.error('保存物料预算失败:', e)
    Notifier.messageError("保存失败: " + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}

const addFabric = () => {
  const newMaterial: BulkBudgetMaterialDto = {
    category: MaterialCategory.FABRIC.name,
    consumption: undefined,
    unitPrice: undefined,
    conversionRate: undefined,
    purchasePrice: undefined,
    taxRate: undefined
  }
  addItem(newMaterial)
  startEdit(editableItems.value[editableItems.value.length - 1])
}

const addAccessory = () => {
  const newMaterial: BulkBudgetMaterialDto = {
    category: MaterialCategory.ACCESSORY.name,
    consumption: undefined,
    unitPrice: undefined,
    conversionRate: undefined,
    purchasePrice: undefined,
    taxRate: undefined
  }
  addItem(newMaterial)
  startEdit(editableItems.value[editableItems.value.length - 1])
}

const handleDeleteItem = async (row: EditableItem<BulkBudgetMaterialDto>) => {
  await Notifier.messageConfirm('确定要删除这条物料预算吗？')
  if (row.item.id) {
    try {
      loading.startLoading()
      await bulkBudgetApi.deleteMaterials([row.item.id])
      deleteItem(row)
      Notifier.messageSuccess("删除成功")
      emits('materials-changed')
    } catch (e) {
      console.error('删除物料预算失败:', e)
      Notifier.messageError("删除失败: " + (e as Error).message)
    } finally {
      loading.finishLoading()
    }
  } else {
    deleteItem(row)
  }
}

</script>
