<template>
  <el-dialog v-model="visible" title="选择可采购物料" width="1400px" :close-on-click-modal="false" :close-on-press-escape="false">
    <div class="mb-4">
      <el-button type="primary" :icon="Refresh" @click="loadMaterials" :loading="materialGrid.isLoading">刷新</el-button>
    </div>

    <el-table row-key="id"
              ref="materialTable"
              border
              native-scrollbar
              :data="materialGrid.rows"
              show-overflow-tooltip
              empty-text="暂无可采购的物料"
              @selection-change="(selection: SalesOrderMaterialDto[])=>materialGrid.select(selection)"
              @row-click="handleRowClick"
              :default-sort="{ prop: 'id', order: 'descending' }">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="物料类型" width="80" align="center" v-slot="{row}">
        <app-dict-render v-if="row.category" :dictionary="SysDictionary.MaterialCategory" :value="row.category" plain/>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="物料分类" prop="subcategory" width="80" v-slot="{row}">
        <app-dict-render v-if="row.category===MaterialCategory.FABRIC.name" :dictionary="bizDictionary.FabricType" :value="row.subcategory"/>
        <app-dict-render v-if="row.category===MaterialCategory.ACCESSORY.name" :dictionary="bizDictionary.AccessoryType" :value="row.subcategory"/>
      </el-table-column>
      <el-table-column label="物料名称" min-width="150" v-slot="{row}">
        <div v-if="row.material">
          <div class="font-bold text-blue-600">{{ row.material.name }}</div>
        </div>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="规格" prop="specification" width="80"/>
      <el-table-column label="成分" prop="composition" width="200"/>
      <el-table-column label="单位" prop="unit" width="60" :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit,true)"/>
      <el-table-column label="需求数量" prop="demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="已采数量" prop="acquiredQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderMaterialStatus)"/>
      <el-table-column label="进展" prop="progress" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderMaterialProgress)"/>
      <el-table-column label="备注" prop="remark" min-width="200"/>
    </el-table>

    <template #footer>
      <div class="flex justify-between items-center">
        <span class="text-gray-600">已选择 {{ materialGrid.selection.length }} 个物料</span>
        <div class="flex gap-2">
          <el-button @click="handleCancel">取消</el-button>
          <el-button type="primary" @click="handleConfirm" :disabled="materialGrid.selection.length === 0">确定 ({{ materialGrid.selection.length }})</el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import {useTemplateRef, watch} from 'vue'
import {Refresh} from "@icon-park/vue-next"
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx"
import type {SalesOrderMaterialDto} from "@/application/model/dto/SalesOrderMaterialDto"
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts"
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type {TableInstance} from 'element-plus'
import {get} from "@vueuse/core";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import purchaseOrderApi from "@/application/api/purchaseOrderApi.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  purchaseOrderId: number
}>()

const emit = defineEmits<{
  'confirm': [materials: SalesOrderMaterialDto[]]
}>()

const materialTable = useTemplateRef<TableInstance>('materialTable')
const visible = defineModel<boolean>('modelValue')
const materialGrid = useDataGrid<SalesOrderMaterialDto>()

const loadMaterials = async () => {
  if (!props.purchaseOrderId) {
    materialGrid.updateRows([])
    return
  }
  try {
    materialGrid.startLoading()
    const rows = await purchaseOrderApi.listPurchasableMaterials(props.purchaseOrderId)
    materialGrid.updateRows(rows)
  } catch (error) {
    console.error('加载可采购物料失败:', error)
  } finally {
    materialGrid.finishLoading()
  }
}

const handleCancel = () => {
  visible.value = false
}

const handleConfirm = () => {
  emit('confirm', materialGrid.selection)
  visible.value = false
}

const handleRowClick = (row: SalesOrderMaterialDto) => {
  get(materialTable)?.toggleRowSelection(row)
}

watch(visible, (newVal) => {
  if (newVal) {
    loadMaterials()
  } else {
    materialGrid.clear()
  }
})

watch(() => props.purchaseOrderId, () => {
  if (visible.value) {
    loadMaterials()
  }
})
</script>
