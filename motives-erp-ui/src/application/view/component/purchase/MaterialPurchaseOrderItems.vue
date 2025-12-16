<template>
  <app-panel title="采购项目" :icon="List">
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddMaterialPlan()">添加物料计划</el-button>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addNew()">添加</el-button>
    </template>

    <el-table :data="editableItems" border empty-text="暂无采购项目" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick" native-scrollbar>
      <el-table-column label="ID" width="60" prop="item.id" :formatter="appGridFormatter.onEmpty('新')" fixed="left" v-slot="{row}">
        <span>{{ row.item.id }}</span>
        <br>
        <app-array-editor-state :item="row"/>
      </el-table-column>
      <el-table-column label="订单编号" prop="item.salesOrderNo" width="120"/>
      <el-table-column label="客户订单号" prop="item.salesOrderCustomerOrderNo" width="150"/>
      <el-table-column label="款号" prop="item.salesOrderStyleNo" width="100"/>
      <el-table-column label="物料类别" prop="item.materialCategory" width="120" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
      <el-table-column label="物料" width="150" v-slot="{row}">
        <span>{{ getMaterialName(row.item) || '-' }}</span>
      </el-table-column>
      <el-table-column label="需求数量" prop="item.demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="已采购数量" prop="item.acquiredQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="待采购数量" prop="item.pendingQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="采购数量" prop="item.quantity" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="不含税总金额" prop="item.totalAmount" width="120" align="right" :formatter="appGridFormatter.money()"/>
      <el-table-column label="税额" prop="item.taxAmount" width="100" align="right" :formatter="appGridFormatter.money()"/>
      <el-table-column label="含税总金额" prop="item.totalAmountWithTax" width="120" align="right" :formatter="appGridFormatter.money()"/>
      <el-table-column label="操作" width="300" align="center" fixed="right" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing"/>
          <el-button type="primary" :icon="List" @click="handleViewDetails(row)"/>
          <el-button type="warning" :icon="Delete" @click="markDeleted(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>

    <material-purchase-order-details v-if="selectedItem" :item="selectedItem" :order="props.order" @saved="handleDetailsSaved"/>

    <el-dialog v-model="showMaterialPlanSelector" title="选择物料计划" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4 space-y-4">
        <el-form :model="materialPlanFilter" inline label-width="6em">
          <el-form-item label="客户">
            <customer-select v-model="materialPlanFilter.customerId" clearable placeholder="请选择客户" style="width: 200px"/>
          </el-form-item>
          <el-form-item label="款号">
            <el-input v-model.trim="materialPlanFilter.styleNo" clearable placeholder="请输入款号" style="width: 200px"/>
          </el-form-item>
          <el-form-item label="物料名称">
            <el-input v-model.trim="materialPlanFilter.materialName" clearable placeholder="请输入物料名称" style="width: 200px"/>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="applyMaterialPlanFilter" :loading="materialPlanGrid.isLoading">查询</el-button>
            <el-button :icon="Undo" @click="resetMaterialPlanFilter">重置</el-button>
            <el-button type="primary" :icon="Refresh" @click="loadMaterialPlansForSelector" :loading="materialPlanGrid.isLoading">刷新</el-button>
          </el-form-item>
        </el-form>
      </div>
      <el-table row-key="id" ref="materialPlanTable" border native-scrollbar :data="materialPlanGrid.rows" show-overflow-tooltip empty-text="暂无可选择的物料计划" @selection-change="(selection: MaterialPlanDto[])=>materialPlanGrid.select(selection)" @row-click="handleMaterialPlanRowClick">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="订单编号" prop="salesOrder.no" width="120"/>
        <el-table-column label="客户订单号" width="120" v-slot="{row}">
          <span>{{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
        </el-table-column>
        <el-table-column label="客户" prop="customer.name" width="120"/>
        <el-table-column label="款号" prop="styleNo" width="100"/>
        <el-table-column label="物料" prop="material.name" width="150"/>
        <el-table-column label="物料类别" prop="material.category" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
        <el-table-column label="需求数量" prop="demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="待采数量" prop="pendingQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialPlanStatus)"/>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ materialPlanGrid.selection.length }} 个物料计划</span>
          <div class="flex gap-2">
            <el-button @click="showMaterialPlanSelector = false">取消</el-button>
            <el-button type="primary" @click="handleConfirmMaterialPlanSelect" :disabled="materialPlanGrid.selection.length === 0">确定 ({{ materialPlanGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, ref, toRefs, useTemplateRef, watch} from "vue";
import {Back, Check, Delete, Edit, List, Plan, Plus, Refresh, Search, Undo} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto.ts";
import type {MaterialPurchaseItemDto} from "@/application/model/dto/MaterialPurchaseItemDto.ts";
import type {MaterialPurchaseDetailDto} from "@/application/model/dto/MaterialPurchaseDetailDto.ts";
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
// @ts-ignore
import MaterialPurchaseOrderDetails from "@/application/view/component/purchase/MaterialPurchaseOrderDetails.vue";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import utils from "@/framework/util/Utils.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type {TableInstance} from "element-plus";
import {get} from "@vueuse/core";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";

const props = defineProps<{
  order: MaterialPurchaseOrderDto;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const selectedItem = ref<MaterialPurchaseItemDto | null>(null)
const {order} = toRefs(props)
const showMaterialPlanSelector = ref(false)
const materialPlanTable = useTemplateRef<TableInstance>('materialPlanTable')
const materialPlanGrid = useDataGrid<MaterialPlanDto>()
const allMaterialPlans = ref<MaterialPlanDto[]>([])
const materialPlanFilter = ref({
  customerId: null as number | null,
  styleNo: '',
  materialName: ''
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
} = useArrayEditor<MaterialPurchaseItemDto>([])

const loadItems = async () => {
  if (!order.value?.id) return
  try {
    loading.startLoading();
    const items = await materialPurchaseOrderApi.listItems(order.value.id);
    initial(items);
  } finally {
    loading.finishLoading();
  }
};

watch(() => order.value?.id, (newId) => {
  if (newId) {
    loadItems()
  } else {
    initial([])
  }
}, {immediate: true})

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对采购项目有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading();

    const {deleted, changed} = getChangedItems();

    for (let i = 0; i < editableItems.length; i++) {
      const editableItem = editableItems[i];
      if (editableItem.isDeleted) continue;
      
      const item = editableItem.item;
      if (!item.materialCategory) {
        Notifier.messageError(`第${i + 1}行：物料类别必填`)
        return
      }
      if (item.quantity == null || item.quantity < 0) {
        Notifier.messageError(`第${i + 1}行：采购数量必填且必须大于等于0`)
        return
      }
      
      // 校验采购明细
      if (item.details && item.details.length > 0) {
        for (let j = 0; j < item.details.length; j++) {
          const detail = item.details[j];
          if (!detail.supplierMaterialId) {
            Notifier.messageError(`第${i + 1}行采购明细第${j + 1}行：供应商物料必填`)
            return
          }
          if (detail.quantity == null || detail.quantity < 0) {
            Notifier.messageError(`第${i + 1}行采购明细第${j + 1}行：采购数量必填且必须大于等于0`)
            return
          }
          if (detail.price == null || detail.price < 0) {
            Notifier.messageError(`第${i + 1}行采购明细第${j + 1}行：采购单价必填且必须大于等于0`)
            return
          }
        }
      }
    }

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      if (ids.length > 0) {
        await materialPurchaseOrderApi.deleteItems(ids)
      }
    }

    if (changed.length > 0) {
      if (order.value?.id) {
        // 在保存前，确保所有采购项目的费用字段都已计算
        for (const item of changed) {
          if (item.details && item.details.length > 0) {
            // 如果费用字段未计算，则根据明细重新计算
            if (item.totalAmountWithTax == null || item.totalAmount == null || item.taxAmount == null) {
              calculateItemFromDetails(item)
            }
          }
        }
        // 保存采购项目（后端会自动保存每个项目的明细）
        const savedItems = await materialPurchaseOrderApi.saveItems(order.value.id, changed);
        XEUtils.merge(changed!, savedItems)
      }
    }
    
    // 同时保存所有未更改但可能有明细更新的采购项目
    // 这些明细是在采购明细窗口中保存的（只在前台保存，未调用后端接口）
    const itemsWithDetailChanges: MaterialPurchaseItemDto[] = []
    for (let i = 0; i < editableItems.length; i++) {
      const editableItem = editableItems[i];
      if (editableItem.isDeleted) continue;
      
      const item = editableItem.item;
      // 如果项目已保存且有明细，但不在changed列表中，也需要检查并保存明细
      if (item.id && item.details && item.details.length > 0) {
        const isInChanged = changed.some(ci => ci.id === item.id);
        if (!isInChanged) {
          // 检查明细是否有未保存的更改（通过检查是否有新明细或已删除的明细）
          const originalDetails = editableItem.original?.details || [];
          const currentDetails = item.details || [];
          // 检查是否有新明细（没有id）或明细数量有变化
          const hasNewDetails = currentDetails.some(d => !d.id);
          const hasDetailCountChange = originalDetails.length !== currentDetails.length;
          // 检查是否有明细被修改（通过比较原始明细和当前明细）
          const hasDetailModified = currentDetails.some(currentDetail => {
            if (!currentDetail.id) return true; // 新明细
            const originalDetail = originalDetails.find(od => od.id === currentDetail.id);
            if (!originalDetail) return true; // 找不到原始明细，可能是新添加的
            // 比较关键字段是否有变化
            return originalDetail.supplierMaterialId !== currentDetail.supplierMaterialId ||
                   originalDetail.quantity !== currentDetail.quantity ||
                   originalDetail.price !== currentDetail.price;
          });
          
          if (hasNewDetails || hasDetailCountChange || hasDetailModified) {
            itemsWithDetailChanges.push(item)
          }
        }
      }
    }
    
    // 批量保存有明细变更的采购项目
    if (itemsWithDetailChanges.length > 0 && order.value?.id) {
      // 在保存前，确保所有采购项目的费用字段都已计算
      for (const item of itemsWithDetailChanges) {
        if (item.details && item.details.length > 0) {
          // 如果费用字段未计算，则根据明细重新计算
          if (item.totalAmountWithTax == null || item.totalAmount == null || item.taxAmount == null) {
            calculateItemFromDetails(item)
          }
        }
      }
      await materialPurchaseOrderApi.saveItems(order.value.id, itemsWithDetailChanges);
    }

    emits('saved')
    merge()
    Notifier.messageSuccess("采购项目已保存")
  } finally {
    loading.finishLoading();
  }
}

const addNew = () => {
  addItem({
    materialCategory: order.value?.materialCategory,
    quantity: 0
  } as MaterialPurchaseItemDto);
}

const handleRowDblClick = (row: EditableItem<MaterialPurchaseItemDto>) => {
  if (!row.isEditing) {
    startEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<MaterialPurchaseItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const getMaterialName = (item: MaterialPurchaseItemDto): string => {
  if (!item.details || item.details.length === 0) {
    return ''
  }
  const materialNames = new Set<string>()
  item.details.forEach(detail => {
    if (detail.material?.name) {
      materialNames.add(detail.material.name)
    }
  })
  return Array.from(materialNames).join('、')
}

const calculateItemFromDetails = (item: MaterialPurchaseItemDto) => {
  if (!item || !item.details || item.details.length === 0) {
    item.quantity = 0
    item.totalAmountWithTax = 0
    item.totalAmount = 0
    item.taxAmount = 0
    return
  }
  
  // 计算采购数量：明细数量求和
  const quantity = item.details.reduce((sum, detail) => {
    return sum + (detail.quantity || 0)
  }, 0)
  
  // 计算含税总金额：明细数量*单价求和
  const totalAmountWithTax = item.details.reduce((sum, detail) => {
    const qty = detail.quantity || 0
    const price = detail.price || 0
    return sum + (qty * price)
  }, 0)
  
  // 计算不含税总金额：含税总金额 / (1 + 税率/100)
  const taxRate = order.value?.taxRate || 0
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
  item.quantity = quantity
  item.totalAmountWithTax = totalAmountWithTax
  item.totalAmount = totalAmount
  item.taxAmount = taxAmount
}

const handleViewDetails = (row: EditableItem<MaterialPurchaseItemDto>) => {
  selectedItem.value = row.item
}

const handleDetailsSaved = () => {
  selectedItem.value = null
  // 不重新加载数据，避免覆盖未保存的更改
  // loadItems()
}

const handleAddMaterialPlan = () => {
  if (!order.value?.id) {
    Notifier.messageWarning('请先保存采购订单')
    return
  }
  resetMaterialPlanFilter()
  showMaterialPlanSelector.value = true
}

const loadMaterialPlansForSelector = async () => {
  if (!order.value?.id) {
    Notifier.messageWarning('请先保存采购订单')
    return
  }
  try {
    materialPlanGrid.startLoading()
    allMaterialPlans.value = await materialPurchaseOrderApi.listAvailableMaterialPlans(order.value.id)
    applyMaterialPlanFilter()
  } catch (error) {
    console.error('加载物料计划失败:', error)
    Notifier.messageError('加载物料计划失败')
  } finally {
    materialPlanGrid.finishLoading()
  }
}

const filteredMaterialPlans = computed(() => {
  let filtered = [...allMaterialPlans.value]
  
  if (materialPlanFilter.value.customerId) {
    filtered = filtered.filter(plan => plan.customerId === materialPlanFilter.value.customerId)
  }
  
  if (materialPlanFilter.value.styleNo) {
    const styleNo = materialPlanFilter.value.styleNo.toLowerCase()
    filtered = filtered.filter(plan => plan.styleNo?.toLowerCase().includes(styleNo))
  }
  
  if (materialPlanFilter.value.materialName) {
    const materialName = materialPlanFilter.value.materialName.toLowerCase()
    filtered = filtered.filter(plan => plan.material?.name?.toLowerCase().includes(materialName))
  }
  
  return filtered
})

const applyMaterialPlanFilter = () => {
  materialPlanGrid.updateRows(filteredMaterialPlans.value)
}

const resetMaterialPlanFilter = () => {
  materialPlanFilter.value = {
    customerId: order.value?.customerId ?? null,
    styleNo: order.value?.styleNo || '',
    materialName: ''
  }
  applyMaterialPlanFilter()
}

const handleMaterialPlanRowClick = (row: MaterialPlanDto) => {
  get(materialPlanTable)?.toggleRowSelection(row)
}

const handleConfirmMaterialPlanSelect = async () => {
  const selectedPlans = materialPlanGrid.selection
  if (selectedPlans.length === 0) {
    Notifier.messageWarning('请选择要添加的物料计划')
    return
  }

  try {
    // 不再合并，选择几条就展示几条
    for (const plan of selectedPlans) {
      const details: MaterialPurchaseDetailDto[] = []
      
      if (plan.requirements && plan.requirements.length > 0) {
        plan.requirements.forEach(req => {
          details.push({
            materialId: plan.materialId,
            material: plan.material,
            quantity: req.demandQty || 0,
            price: 0,
            materialRequirementId: req.id,
            salesOrderId: req.salesOrderId,
            salesOrderItemId: req.salesOrderItemId
          } as MaterialPurchaseDetailDto)
        })
      } else {
        details.push({
          materialId: plan.materialId,
          material: plan.material,
          quantity: plan.demandQty || 0,
          price: 0,
          materialRequirementId: undefined,
          salesOrderId: plan.salesOrderId,
          salesOrderItemId: undefined
        } as MaterialPurchaseDetailDto)
      }
      
      // 从物料计划的销售订单信息中获取订单编号、客户订单号、款号
      let salesOrderNo: string | undefined = undefined
      let salesOrderCustomerOrderNo: string | undefined = undefined
      let salesOrderStyleNo: string | undefined = undefined
      
      if (plan.salesOrder) {
        salesOrderNo = plan.salesOrder.no
        salesOrderCustomerOrderNo = plan.salesOrder.customerOrderNo
        if (plan.salesOrder.customerOrderItemNo) {
          salesOrderCustomerOrderNo = salesOrderCustomerOrderNo + '-' + plan.salesOrder.customerOrderItemNo
        }
        salesOrderStyleNo = plan.salesOrder.styleNo
      } else if (plan.styleNo) {
        // 如果没有salesOrder，使用plan的styleNo
        salesOrderStyleNo = plan.styleNo
      }
      
      addItem({
        materialCategory: plan.material?.category || order.value?.materialCategory,
        demandQty: plan.demandQty || 0,
        acquiredQty: plan.acquiredQty || 0,
        pendingQty: plan.pendingQty || 0,
        quantity: 0,
        materialPlanId: plan.id?.toString(),
        salesOrderId: plan.salesOrderId,
        salesOrderNo: salesOrderNo,
        salesOrderCustomerOrderNo: salesOrderCustomerOrderNo,
        salesOrderStyleNo: salesOrderStyleNo,
        details: details
      } as MaterialPurchaseItemDto)
    }

    Notifier.messageSuccess('添加成功')
    showMaterialPlanSelector.value = false
    materialPlanGrid.clear()
  } catch (error) {
    console.error('添加物料计划失败:', error)
    Notifier.messageError('添加物料计划失败')
  }
}

watch(showMaterialPlanSelector, (newVal) => {
  if (newVal) {
    loadMaterialPlansForSelector()
  } else {
    materialPlanGrid.clear()
  }
})
</script>

