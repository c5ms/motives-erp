<template>
  <app-panel :icon="List" title="物料预算">
    <template #buttons>
      <div class="space-x-1 inline-block">
        <el-button-group>
          <el-button v-if="isAnyEditing" :icon="Save" :loading="loading.isLoading" type="success" @click="saveAll()">保存全部</el-button>
          <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消修改</el-button>
        </el-button-group>
        <el-button-group>
          <el-button :disabled="!BulkBudgetService.canEdit(props.budget)" :icon="ImportAndExport" :loading="loading.isLoading" type="primary" @click="handleImportFromBom()">从BOM导入</el-button>
          <el-button :disabled="!BulkBudgetService.canEdit(props.budget)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addFabric()">添加面料</el-button>
          <el-button :disabled="!BulkBudgetService.canEdit(props.budget)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addAccessory()">添加辅料</el-button>
        </el-button-group>
      </div>
    </template>
    <el-table key="item.id"
              :data="editableItems"
              :row-class-name="getRowClass"
              border
              cell-class-name="rich-cell"
              empty-text="暂无物料项目"
              height="100%"
              @row-dblclick="(row:EditableItem<BulkBudgetMaterialDto>)=>{ handleStartEdit(row)}">
      <el-table-column v-slot="{row}" fixed="left" label="条目" width="150">
        <div class="rich-cell-box h-24">
          <div class="space-y-1 divide-y divide-gray-100">
            <div class="text-xs space-x-1 pb-0.5 divide-x divide-gray-100">
              <span>编号 </span>
              <span>{{ row.item.id || '新' }}</span>
            </div>
            <div class="grid grid-cols-2">
              <div class="text-xs space-x-1 pb-0.5  divide-x divide-gray-100">
                <span>类型</span>
                <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.item.category" plain/>
              </div>
              <div class="text-xs space-x-1 pb-0.5  divide-x divide-gray-100">
                <span>操作</span>
                <app-array-editor-state :item="row"/>
              </div>
            </div>
            <div v-if="BulkBudgetService.canEdit(props.budget)" class="border-gray-200 justify-between">
              <el-button-group>
                <el-button :disabled="isAnyEditing" type="danger" @click="handleDeleteItem(row)">删除</el-button>
              </el-button-group>
            </div>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" fixed="left" label="部位">
        <div class="rich-cell-box h-24">
          <rich-cell-editor type="textarea" v-model="row.item.part" :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)" @change="markChanged(row)"/>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料" width="400">
        <material-cell v-model:material="row.item.material"
                      v-model:materialId="row.item.materialId"
                      :editable="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                      :filterCategory="row.item.category"
                      use-quick-select
                      border
                      class="h-24 bg-sky-50!"
                       :columns="3"
                      show-main
                      @select="(mat: MaterialDto|null)=>handleSelectMat(row, mat)"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="预算" width="200">
        <div class="rich-cell-box h-24 space-y-1 divide-y divide-gray-100">
          <div class="flex space-x-1">
            <div class="w-20 text-gray-500">预算单耗</div>
            <div class="grow">
              <rich-cell-editor v-model="row.item.consumption"
                            :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                            :suffix="row.item.material?.baseUnit || ''"
                            type="number"
                            :precision="2"
                            @change="markChanged(row)"/>
            </div>
          </div>
          <div class="flex space-x-1">
            <div class="w-20 text-gray-500">预算单价</div>
            <div class="grow">
              <rich-cell-editor v-model="row.item.unitPrice"
                            :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                            type="number"
                            :precision="2"
                            @change="markChanged(row)"/>
            </div>
          </div>
          <div class="flex space-x-1">
            <div class="w-20 text-gray-500">预算成本</div>
            <div class="grow font-semibold text-orange-600">
              {{ row.item.amount != null ? Utils.formatter.money(row.item.amount) : '-' }}
            </div>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-for="(order) in boundOrders" :key="order.id" :label="order.no || order.customerOrderNo" width="120">
        <template #header>
          <div class="text-xs rounded border border-gray-200 bg-sky-100 p-1">
            <div v-if="order.no">{{ order.no }}</div>
            <div v-if="order.customerOrderNo">客户单号：{{ order.customerOrderNo }}</div>
            <div v-if="order.totalQuantity">件数：{{ order.totalQuantity }}</div>
          </div>
        </template>
        <template #default="{row}">
          <div class="rich-cell-box h-24">
            <rich-cell-checkbox
                :model-value="row.item.orderIds?.includes(order.id!) || false"
                :is-editing="row.isEditing && BulkBudgetService.canEdit(props.budget)"
                :disabled="!BulkBudgetService.canEdit(props.budget)"
                size="large"
                @change="(checked: boolean) => handleOrderCheckboxChange(row, order.id!, checked)">
            </rich-cell-checkbox>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {List, Save, Back, Plus, ImportAndExport, Delete} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type BulkBudgetDto from "@/application/model/dto/BulkBudgetDto.ts";
import type BulkBudgetMaterialDto from "@/application/model/dto/BulkBudgetMaterialDto.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import Utils from "@/framework/util/Utils.ts";
import {computed, watch, ref, onMounted} from "vue";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import bulkBudgetApi from "@/application/api/bulkBudgetApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import BulkBudgetService from "@/application/service/BulkBudgetService.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import RichCellCheckbox from "@/application/view/common/RichCellCheckbox.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import XEUtils from "xe-utils";

const props = defineProps<{
  budget: BulkBudgetDto
}>()

const emits = defineEmits(['materials-changed'])

const loading = useLoading()
const boundOrders = ref<BulkOrderDto[]>([])

const {
  markChanged,
  startEdit,
  startEditAll,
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

// 加载预算关联的订单
const loadBoundOrders = async () => {
  try {
    const orders = await bulkBudgetApi.listBoundOrders(props.budget.id!)
    boundOrders.value = orders
  } catch (e) {
    console.error('加载订单失败:', e)
  }
}

// 监听budget变化，重新初始化
watch(() => props.budget.materials, (newMaterials) => {
  if (newMaterials) {
    initial(newMaterials)
  }
}, {deep: true})

// 监听budget.id变化，重新加载订单
watch(() => props.budget.id, () => {
  if (props.budget.id) {
    loadBoundOrders()
  }
}, {immediate: true})

onMounted(() => {
  if (props.budget.id) {
    loadBoundOrders()
  }
})

const getRowClass = ({row}: {row: EditableItem<BulkBudgetMaterialDto>}) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const handleStartEdit = (row: EditableItem<BulkBudgetMaterialDto>) => {
  if (BulkBudgetService.canEdit(props.budget)) {
    startEdit(row)
  }
}

// 初始化orderIds数组
watch(editableItems, () => {
  editableItems.forEach(item => {
    if (!item.item.orderIds) {
      item.item.orderIds = []
    }
  })
}, {deep: true, immediate: true})

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对物料预算有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()
    const {changed, deleted} = getChangedItems()

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null)
      await bulkBudgetApi.deleteMaterials(ids)
    }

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

const handleImportFromBom = async () => {
  try {
    await Notifier.messageConfirm('确定要从BOM导入物料预算吗？这将查找订单关联的大货计划，并计算所有匹配订单的物料。')
    loading.startLoading()
    const imported = await bulkBudgetApi.importFromBom(props.budget.id!)
    Notifier.messageSuccess(`成功导入 ${imported.length} 条物料预算`)
    emits('materials-changed')
  } catch (e) {
    console.error('从BOM导入失败:', e)
    Notifier.messageError("导入失败: " + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}

const addFabric = () => {
  const newMaterial: BulkBudgetMaterialDto = {
    category: MaterialCategory.FABRIC.name,
    styleNo: props.budget.styleNo,
    consumption: undefined,
    unitPrice: undefined,
    lossRate: undefined,
    amount: undefined,
    orderIds: []
  }
  addItem(newMaterial)
}

const addAccessory = () => {
  const newMaterial: BulkBudgetMaterialDto = {
    category: MaterialCategory.ACCESSORY.name,
    styleNo: props.budget.styleNo,
    consumption: undefined,
    unitPrice: undefined,
    lossRate: undefined,
    amount: undefined,
    orderIds: []
  }
  addItem(newMaterial)
}

const handleSelectMat = (row: EditableItem<BulkBudgetMaterialDto>, mat: MaterialDto | null) => {
  if (mat) {
    row.item.materialId = mat.id
    row.item.material = mat
    // 如果单价为空，从物料获取默认单价
    if (!row.item.unitPrice && mat.purchasePrice) {
      row.item.unitPrice = parseFloat(mat.purchasePrice)
    }
    markChanged(row)
  }
}

const handleOrderCheckboxChange = (row: EditableItem<BulkBudgetMaterialDto>, orderId: number, checked: boolean) => {
  if (!row.item.orderIds) {
    row.item.orderIds = []
  }
  if (checked) {
    if (!row.item.orderIds.includes(orderId)) {
      row.item.orderIds.push(orderId)
    }
  } else {
    row.item.orderIds = row.item.orderIds.filter(id => id !== orderId)
  }
  markChanged(row)
}

const handleDeleteItem = async (row: EditableItem<BulkBudgetMaterialDto>) => {
  await Notifier.messageConfirm('确定要删除这条物料预算吗？')
  deleteItem(row)
  // 如果是已存在的记录，需要调用API删除
  if (row.item.id) {
    try {
      await bulkBudgetApi.deleteMaterials([row.item.id])
      Notifier.messageSuccess("删除成功")
      emits('materials-changed')
    } catch (e) {
      console.error('删除物料预算失败:', e)
      Notifier.messageError("删除失败: " + (e as Error).message)
    }
  }
}

</script>
