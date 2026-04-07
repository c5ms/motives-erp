<template>
  <app-panel :icon="List">
    <template #title>
      <span class="inline-flex items-center gap-2 flex-wrap">
        <span>采购明细</span>
     
      </span>
    </template>
    <template #buttons>
      <el-button :icon="Plus" type="primary" @click="handleCreate">添加</el-button>
    </template>

    <el-table v-loading="loading.isLoading"
              :data="items"
              border
              empty-text="暂无明细"
              row-key="id"
              show-overflow-tooltip
              @row-dblclick="onRowDblClick">
      <el-table-column fixed="left" label="#" prop="id" width="60" :formatter="appGridFormatter.onEmpty('新')"/>
      <el-table-column label="供应商货号" min-width="120" prop="material.supplierArticle" :formatter="appGridFormatter.link(openEditFromLink)"/>
      <el-table-column label="内部货号" min-width="100" prop="material.internalArticle"/>
      <el-table-column label="客户品号" min-width="120" prop="material.customerArticle"/>
      <el-table-column label="开票品名" min-width="160" prop="material.invoiceName"/>
      <el-table-column label="规格" min-width="100" prop="material.specification"/>
      <el-table-column label="成分" min-width="100" prop="material.composition"/>
      <el-table-column label="颜色" min-width="80" prop="material.color"/>
      <el-table-column label="克重" min-width="90" prop="material.weight" />
      <el-table-column label="采购单位" min-width="90" prop="material.purchaseUnit"/>
      <el-table-column label="使用单位" min-width="90" prop="material.baseUnit"/>
      <el-table-column label="转换比率" min-width="90" prop="material.conversionRate" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="采购单价" min-width="110" prop="material.price" :formatter="appGridFormatter.moneyFromRow((r) => r.material?.purchaseCurrency, 2)"/>
      <el-table-column label="起订量" min-width="80" prop="material.minimumOrderQuantity" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="供应商" min-width="120" prop="supplier.shortName"/>
      <el-table-column label="数量" prop="quantity" width="80" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="备注" min-width="120" prop="remark"/>
      <el-table-column v-if="MaterialPurchaseOrderService.canEdit(order)" align="center" fixed="right" label="操作" width="200">
        <template #default="{row}">
          <el-button-group>
            <el-button :disabled="!order.id" :icon="Edit" type="primary" @click="openEdit(row)"/>
            <el-button :disabled="!order.id" :icon="CopyDocument" type="primary" @click="openCopy(row)"/>
            <el-button :disabled="!order.id" :icon="Delete" type="warning" @click="handleDelete(row)"/>
          </el-button-group>
        </template>
      </el-table-column>
    </el-table>

    <!-- 简单模式：useDataEditor + AppEditorWindow（内部 app-window）+ AppEditorView -->
    <app-editor-window :editor="itemEditor" height="520px" title="采购明细条目" width="640px" @close="onEditorClose">
      <app-editor-view :editor="itemEditor" show-logs @save="saveItem">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!canEditItem"
                       :icon="Check"
                       :loading="itemEditor.isLoading"
                       type="primary"
                       @click="saveItem">保存</el-button>
            <el-button v-if="itemEditor.data?.id"
                       :disabled="!canEditItem"
                       :icon="Delete"
                       :loading="itemEditor.isLoading"
                       type="danger"
                       @click="handleDeleteInEditor">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <el-form ref="formRef" :model="itemEditor.data" class="space-y-1 pr-8" label-width="7em" @submit.prevent>
            <el-form-item :rules="[{required: true, message: '请选择物料'}]" label="物料" prop="materialId">
              <material-cell v-model:material="itemEditor.data.material"
                             v-model:materialId="itemEditor.data.materialId"
                             :editable="true"
                             :filterCategory="order.category"
                             border
                             :columns="4"
                             show-main
                             show-others
                             @select="onMaterialSelect"/>
            </el-form-item>
            <el-form-item label="供应商" prop="supplierId">
              <supplier-select-v2 v-model="itemEditor.data.supplierId"
                                  class="w-full"
                                  clearable
                                  placeholder="请选择供应商"
                                  @select="onSupplierSelect"/>
            </el-form-item>
            <el-form-item :rules="[{required: true, message: '请填写数量'}]" label="数量" prop="quantity">
              <el-input type="number" v-model="itemEditor.data.quantity"
                               :controls="false"
                               :min="0"
                               :precision="2"
                               class="w-full"
                               placeholder="数量"/>
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model.trim="itemEditor.data.remark" :rows="3" clearable maxlength="500" placeholder="备注" type="textarea"/>
            </el-form-item>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-panel>
</template>

<script lang="ts" setup>
import {computed, useTemplateRef} from "vue";
import {Check, CopyDocument, Delete, Edit, List, Plus} from "@element-plus/icons-vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto"
import type {MaterialPurchaseOrderItemDto} from "@/application/model/dto/MaterialPurchaseOrderItemDto"
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import MaterialPurchaseOrderService from "@/application/service/MaterialPurchaseOrderService.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type {MaterialDto} from "@/application/model/dto/MaterialDto"
import type {SupplierDto} from "@/application/model/dto/SupplierDto.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import XEUtils from "xe-utils/ctor";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  order: MaterialPurchaseOrderDto
}>()

const emits = defineEmits(['saved'])

const loading = useLoading()
const formRef = useTemplateRef<FormInstance>('formRef')
const itemEditor = useDataEditor<MaterialPurchaseOrderItemDto>()

const items = computed(() => props.order.items ?? [])

const canEditItem = computed(() => {
  return !!(props.order.id && MaterialPurchaseOrderService.canEdit(props.order))
})


const handleCreate = () => {
  if (!props.order.id) {
    Notifier.messageWarning('请先保存采购单基本信息')
    return
  }
  itemEditor.edit({
    category: props.order.category,
    quantity: 0,
  } as MaterialPurchaseOrderItemDto)
}

const openEdit = (row: MaterialPurchaseOrderItemDto) => {
  if (!props.order.id) {
    Notifier.messageWarning('请先保存采购单基本信息')
    return
  }
  itemEditor.edit(XEUtils.clone(row, true))
}

const openEditFromLink = (row: MaterialPurchaseOrderItemDto) => {
  if (!canEditItem.value) {
    return
  }
  openEdit(row)
}

const openCopy = (row: MaterialPurchaseOrderItemDto) => {
  if (!props.order.id) {
    Notifier.messageWarning('请先保存采购单基本信息')
    return
  }
  const cloned = XEUtils.clone(row, true) as MaterialPurchaseOrderItemDto
  delete cloned.id
  itemEditor.edit(cloned)
}

const onRowDblClick = (row: MaterialPurchaseOrderItemDto) => {
  if (canEditItem.value) {
    openEdit(row)
  }
}

const onEditorClose = () => {
  itemEditor.close()
}

const onMaterialSelect = (mat: MaterialDto | null) => {
  if (!mat?.id) {
    return
  }
  itemEditor.data.material = mat as MaterialDto
  itemEditor.data.materialId = mat.id
  if (mat.supplier) {
    itemEditor.data.supplier = mat.supplier
    itemEditor.data.supplierId = mat.supplier.id
  } else {
    itemEditor.data.supplier = undefined
    itemEditor.data.supplierId = undefined
  }
}

const onSupplierSelect = (supplier: SupplierDto | null) => {
  itemEditor.data.supplier = supplier ?? undefined
  if (supplier?.id) {
    itemEditor.data.supplierId = supplier.id
  } else {
    itemEditor.data.supplierId = undefined
  }
}

const saveItem = async () => {
  await get(formRef)?.validate()
  if (!props.order.id) {
    Notifier.messageWarning('请先保存采购单基本信息')
    return
  }
  try {
    itemEditor.startWriting()
    const payload = XEUtils.clone(itemEditor.data, true) as MaterialPurchaseOrderItemDto
    payload.quantity = typeof payload.quantity === 'string' ? parseFloat(payload.quantity) || 0 : payload.quantity
    const res = await materialPurchaseOrderApi.saveItem(props.order.id, payload)
    itemEditor.merge(res)
    itemEditor.addSuccess('明细已保存')
    emits('saved')
    itemEditor.close()
  } catch (e) {
    if (e !== false) {
      itemEditor.addError(e as Error)
    }
  } finally {
    itemEditor.finishWriting()
  }
}

const handleDelete = async (row: MaterialPurchaseOrderItemDto) => {
  if (!props.order.id || !row.id) {
    return
  }
  try {
    await Notifier.messageConfirm('您确定要删除该明细吗？')
    loading.startLoading()
    await materialPurchaseOrderApi.deleteItem(props.order.id, row.id)
    emits('saved')
    Notifier.messageSuccess('明细已删除')
  } catch (e) {
    console.error('删除明细失败:', e)
    Notifier.messageError('删除失败: ' + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}

const handleDeleteInEditor = async () => {
  const id = itemEditor.data?.id
  if (!props.order.id || !id) {
    return
  }
  try {
    await Notifier.messageConfirm('您确定要删除该明细吗？')
    itemEditor.startWriting()
    await materialPurchaseOrderApi.deleteItem(props.order.id, id)
    itemEditor.addWarning('明细已删除')
    emits('saved')
    itemEditor.close()
  } catch (e) {
    console.error('删除明细失败:', e)
    Notifier.messageError('删除失败: ' + (e as Error).message)
  } finally {
    itemEditor.finishWriting()
  }
}
</script>
