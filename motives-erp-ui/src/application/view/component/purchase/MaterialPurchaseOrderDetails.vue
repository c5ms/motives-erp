<template>
  <el-dialog v-model="visible" title="采购明细" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false" :before-close="handleBeforeClose">
    <app-panel title="采购明细" :icon="List">
      <template #buttons>
        <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
        <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing">编辑</el-button>
        <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
      </template>

      <el-table :data="editableItems" border empty-text="暂无采购明细" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick" native-scrollbar>
        <el-table-column label="ID" width="60" prop="item.id" :formatter="appGridFormatter.onEmpty('新')" fixed="left" v-slot="{row}">
          <span>{{ row.item.id }}</span>
          <br>
          <app-array-editor-state :item="row"/>
        </el-table-column>
        <el-table-column label="订单项" width="180" v-slot="{row}">
          <div v-if="row.item.salesOrderItem" class="space-x-1 flex">
            <span>{{ row.item.salesOrderItem.color || '-' }}</span>
            <span>-</span>
            <span>{{ row.item.salesOrderItem.size || '-' }}</span>
            <span>-</span>
            <span>
              <span>{{ row.item.salesOrderItem.totalQuantity || 0 }}</span>
              <app-dict-render v-if="row.item.salesOrder?.unit" :dictionary="bizDictionary.GarmentUnit" :value="row.item.salesOrder.unit" plain class="ml-1"/>
            </span>
          </div>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="物料" prop="item.material.name" width="200">
          <template #default="{row}">
            <material-select v-if="row.isEditing" v-model="row.item.materialId" :category="props.item.materialCategory" @change="handleMaterialChange(row)"/>
            <span v-else>{{ row.item.material?.name || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="供应商物料" prop="item.supplierMaterial.name" width="200">
          <template #default="{row}">
            <el-select v-if="row.isEditing" v-model="row.item.supplierMaterialId" filterable clearable placeholder="请选择供应商物料" style="width: 100%" @change="handleSupplierMaterialChange(row)">
              <el-option v-for="sm in supplierMaterials" :key="sm.id" :value="sm.id" :label="sm.name">
                <div class="flex justify-between">
                  <span>{{ sm.name }}</span>
                  <span v-if="sm.supplierProductNo" class="text-gray-400">({{ sm.supplierProductNo }})</span>
                </div>
              </el-option>
            </el-select>
            <span v-else>{{ row.item.supplierMaterial?.name || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="采购数量" prop="item.quantity" width="100" align="right">
          <template #default="{row}">
            <inline-editor v-if="row.isEditing" v-model="row.item.quantity" type="number" :precision="2" :is-editing="row.isEditing" @change="handleDetailChange(row)"/>
            <span v-else>{{ row.item.quantity != null ? utils.formatter.number(row.item.quantity, {digits: 2}) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="采购单价" prop="item.price" width="100" align="right">
          <template #default="{row}">
            <inline-editor v-if="row.isEditing" v-model="row.item.price" type="number" :precision="2" :is-editing="row.isEditing" @change="handleDetailChange(row)"/>
            <span v-else>{{ row.item.price != null ? utils.formatter.money(row.item.price, {currency: props.order.currency}) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
          <el-button-group>
            <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing"/>
            <el-button type="warning" :icon="Delete" @click="markDeleted(row)"/>
          </el-button-group>
        </el-table-column>
      </el-table>

      <app-panel title="物料需求" :icon="List" class="mt-4" v-if="materialRequirements.length > 0">
        <el-table :data="materialRequirements" border empty-text="暂无物料需求" native-scrollbar>
          <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
            <sales-order-detail-dialog v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" width="120" v-slot="{row}">
            <span>{{ row.salesOrder?.customerOrderNo }}{{ row.salesOrderItem?.customerOrderItemNo ? '-' + row.salesOrderItem.customerOrderItemNo : '' }}</span>
          </el-table-column>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="物料颜色" prop="materialColor" width="100"/>
          <el-table-column label="物料尺码" prop="materialSize" width="100"/>
          <el-table-column label="需求数量" prop="demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="已获取数量" prop="acquiredQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="待获取数量" prop="pendingQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialRequirementStatus)"/>
        </el-table>
      </app-panel>
    </app-panel>
  </el-dialog>
</template>

<script setup lang="ts">
import {computed, ref, watch} from "vue";
import {Back, Check, Delete, Edit, List, Plus} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {MaterialPurchaseItemDto} from "@/application/model/dto/MaterialPurchaseItemDto.ts";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto.ts";
import type {MaterialPurchaseDetailDto} from "@/application/model/dto/MaterialPurchaseDetailDto.ts";
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import MaterialSelect from "@/application/view/component/select/MaterialSelect.vue";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import supplierMaterialApi from "@/application/api/supplierMaterialApi.ts";
import type SupplierMaterialDto from "@/application/model/dto/SupplierMaterialDto.ts";
import type MaterialRequirementDto from "@/application/model/dto/MaterialRequirementDto.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import utils from "@/framework/util/Utils.ts";
import SalesOrderDetailDialog from "@/application/view/component/order/SalesOrderDetailDialog.vue";

const props = defineProps<{
  item: MaterialPurchaseItemDto;
  order: MaterialPurchaseOrderDto;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const supplierMaterials = ref<SupplierMaterialDto[]>([])
const materialRequirements = ref<MaterialRequirementDto[]>([])
const visible = computed({
  get: () => props.item != null,
  set: () => emits('saved')
})

const {
  markChanged,
  markDeleted,
  startEdit,
  startEditAll,
  addItem,
  getChangedItems,
  merge,
  restore,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<MaterialPurchaseDetailDto>([])

const loadSupplierMaterials = async () => {
  if (!props.order?.supplierId || !props.item?.materialCategory) return
  try {
    const result = await supplierMaterialApi.list({
      supplierId: props.order.supplierId,
      category: props.item.materialCategory,
      status: 'ENABLED'
    })
    supplierMaterials.value = result || []
  } catch (e) {
    console.error('加载供应商物料失败:', e)
  }
}

const loadDetails = async () => {
  if (!props.item?.id) return
  try {
    loading.startLoading();
    const details = await materialPurchaseOrderApi.listDetails(props.item.id);
    initial(details);
  } finally {
    loading.finishLoading();
  }
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对采购明细有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const calculateItemFromDetails = () => {
  if (!props.item) return
  
  const details = editableItems.filter(ei => !ei.isDeleted).map(ei => ei.item)
  
  // 计算采购数量：明细数量求和
  const quantity = details.reduce((sum, detail) => {
    return sum + (detail.quantity || 0)
  }, 0)
  
  // 计算含税总金额：明细数量*单价求和
  const totalAmountWithTax = details.reduce((sum, detail) => {
    const qty = detail.quantity || 0
    const price = detail.price || 0
    return sum + (qty * price)
  }, 0)
  
  // 计算不含税总金额：含税总金额 / (1 + 税率/100)
  const taxRate = props.order.taxRate || 0
  let totalAmount = 0
  let taxAmount = 0
  if (taxRate > 0) {
    const divisor = 1 + (taxRate / 100)
    totalAmount = totalAmountWithTax / divisor
    taxAmount = totalAmountWithTax - totalAmount
  } else {
    totalAmount = totalAmountWithTax
    taxAmount = 0
  }
  
  // 更新采购项目的相关字段
  props.item.quantity = quantity
  props.item.totalAmountWithTax = totalAmountWithTax
  props.item.totalAmount = totalAmount
  props.item.taxAmount = taxAmount
}

const saveAll = async () => {
  // 只在前台保存数据，不调用后端接口
  // 统一由采购项目的保存按钮调用后端接口
  try {
    // 根据明细计算并更新采购项目的相关字段
    calculateItemFromDetails()
    // 同步当前状态回父组件
    syncDetailsToParent()
    // 合并更改到原始数据
    merge()
    Notifier.messageSuccess("采购明细已保存（前台）")
  } catch (e) {
    console.error('保存采购明细失败:', e)
    Notifier.messageError("保存失败: " + (e as Error).message)
  }
}

const handleRowDblClick = (row: EditableItem<MaterialPurchaseDetailDto>) => {
  if (!row.isEditing) {
    startEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<MaterialPurchaseDetailDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const handleMaterialChange = (row: EditableItem<MaterialPurchaseDetailDto>) => {
  markChanged(row)
}

const handleDetailChange = (row: EditableItem<MaterialPurchaseDetailDto>) => {
  markChanged(row)
  // 当采购数量或采购单价变化时，重新计算采购项目的相关字段
  calculateItemFromDetails()
}

const handleSupplierMaterialChange = (row: EditableItem<MaterialPurchaseDetailDto>) => {
  // 根据 supplierMaterialId 找到对应的 supplierMaterial 对象
  if (row.item.supplierMaterialId) {
    const supplierMaterial = supplierMaterials.value.find(sm => sm.id === row.item.supplierMaterialId)
    if (supplierMaterial) {
      // 转换为 SupplierMaterialVo 格式
      row.item.supplierMaterial = {
        id: supplierMaterial.id,
        name: supplierMaterial.name,
        supplierProductNo: supplierMaterial.supplierProductNo
      } as any
    } else {
      row.item.supplierMaterial = undefined
    }
  } else {
    row.item.supplierMaterial = undefined
  }
  markChanged(row)
}

const handleBeforeClose = async (done: () => void) => {
  if (isAnyChange.value) {
    try {
      await Notifier.messageConfirm('您对采购明细有更改未保存，您确认要关闭吗？')
      // 恢复未保存的更改
      restore()
      // 同步回父组件，确保采购项目中的数据不丢失
      syncDetailsToParent()
      emits('saved')
      done()
    } catch {
      // 用户取消关闭，不执行 done()，阻止关闭
    }
  } else {
    // 即使没有更改，也要同步当前状态回父组件，确保数据一致
    syncDetailsToParent()
    emits('saved')
    done()
  }
}

const syncDetailsToParent = () => {
  if (props.item) {
    // 将当前 editableItems 的状态同步回 props.item.details
    // 过滤掉已删除的项，并深拷贝避免引用问题
    props.item.details = editableItems
      .filter(ei => !ei.isDeleted)
      .map(ei => {
        const cloned = XEUtils.clone(ei.item, true)
        // 确保 supplierMaterial 对象被正确保留
        if (cloned.supplierMaterialId && !cloned.supplierMaterial) {
          const supplierMaterial = supplierMaterials.value.find(sm => sm.id === cloned.supplierMaterialId)
          if (supplierMaterial) {
            cloned.supplierMaterial = {
              id: supplierMaterial.id,
              name: supplierMaterial.name,
              supplierProductNo: supplierMaterial.supplierProductNo
            } as any
          }
        }
        // 确保 material 对象被正确保留
        if (cloned.materialId && !cloned.material) {
          // material 对象应该已经存在，如果没有则从 editableItems 的 original 中获取
          const originalDetail = ei.original
          if (originalDetail?.material) {
            cloned.material = XEUtils.clone(originalDetail.material, true)
          }
        }
        return cloned
      })
  }
}

const loadMaterialRequirements = async () => {
  if (!props.item?.materialCategory) return
  try {
    const materialIds = editableItems
      .map(item => item.item.materialId)
      .filter(id => id != null) as number[]
    
    if (materialIds.length === 0) {
      materialRequirements.value = []
      return
    }
  } catch (e) {
    console.error('加载物料需求失败:', e)
    materialRequirements.value = []
  }
}

watch(() => props.item, async (newItem) => {
  if (newItem) {
    if (newItem.id) {
      await loadDetails()
    } else if (newItem.details && newItem.details.length > 0) {
      initial([...newItem.details])
    } else {
      initial([])
    }
    await loadSupplierMaterials()
    await loadMaterialRequirements()
  } else {
    initial([])
    materialRequirements.value = []
  }
}, {immediate: true})

</script>

