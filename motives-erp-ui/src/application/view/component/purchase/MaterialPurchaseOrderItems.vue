<template>
  <app-panel title="采购项目" :icon="List">
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddMaterialPlan()" :disabled="!canEdit">添加物料计划</el-button>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing" :disabled="!canEdit">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
    </template>

    <el-table :data="editableItems" border empty-text="暂无采购项目" :row-class-name="getRowClass" native-scrollbar row-key="item.id" show-overflow-tooltip cell-class-name="bg-blue-100">
      <el-table-column type="expand" width="50" v-slot="{row: parentRow}">
        <div class="p-4 pl-12">
          <el-table :data="parentRow.item.details || []" border size="small" empty-text="暂无采购明细" native-scrollbar>
            <el-table-column label="订单项" width="180" v-slot="{row: detail}">
              <div v-if="detail.salesOrderItem" class="space-x-1 flex">
                <span>{{ detail.salesOrderItem.color || '-' }}</span>
                <span>-</span>
                <span>{{ detail.salesOrderItem.size || '-' }}</span>
                <span>-</span>
                <span>
                  <span>{{ detail.salesOrderItem.totalQuantity || 0 }}</span>
                  <app-dict-render v-if="detail.salesOrder?.unit" :dictionary="bizDictionary.GarmentUnit" :value="detail.salesOrder.unit" plain class="ml-1"/>
                </span>
              </div>
              <span v-else class="text-gray-400">-</span>
            </el-table-column>
            <el-table-column label="物料" prop="material.name" width="150"/>
            <el-table-column label="供应商物料" prop="supplierMaterial.name" min-width="280">
              <template #default="{row: detail}">
                <div v-if="parentRow.isEditing && canEdit" class="flex items-center gap-2">
                  <el-button size="small" type="primary" @click="openSupplierMaterialDialog(parentRow, detail)">选择</el-button>
                  <div v-if="detail.supplierMaterial" class="flex flex-col gap-0.5">
                    <div class="text-sm font-medium">{{ detail.supplierMaterial.name }} - {{ detail.supplierMaterial.supplierProductNo }}</div>
                  </div>
                  <span v-else class="text-gray-400">未选择</span>
                </div>
                <div v-else-if="detail.supplierMaterial" class="flex flex-col gap-0.5">
                  <div class="text-sm font-medium">{{ detail.supplierMaterial.name }} - {{ detail.supplierMaterial.supplierProductNo }}</div>
                </div>
                <span v-else class="text-gray-400">-</span>
              </template>
            </el-table-column>
            <el-table-column label="采购单位" prop="supplierMaterial.unit" width="80" align="center" :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit,true)"/>
            <el-table-column label="幅宽(m)" prop="supplierMaterial.width" width="75" :formatter="appGridFormatter.onEmpty('-')"/>
            <el-table-column label="克重" prop="supplierMaterial.gramWeight" width="70" align="right" :formatter="appGridFormatter.number(2)"/>
            <el-table-column label="转换比率" prop="supplierMaterial.conversionRate" width="80" align="right" :formatter="appGridFormatter.number(2)"/>
            <el-table-column label="需求" prop="demandQty" width="70" align="right" :formatter="appGridFormatter.number(2)"/>
            <el-table-column label="已采" prop="acquiredQty" width="70" align="right" :formatter="appGridFormatter.number(2)"/>
            <el-table-column label="待采" prop="pendingQty" width="70" align="right" :formatter="appGridFormatter.number(2)"/>
            <el-table-column label="需求转换" width="80" align="right" v-slot="{row: detail}">
              {{ calculateDemandConversionQty(detail) }}
            </el-table-column>
            <el-table-column label="多采" width="70" align="right" v-slot="{row: detail}">
              {{ calculateOverPurchaseQty(detail) }}
            </el-table-column>
            <el-table-column label="多采率" width="70" align="right" v-slot="{row: detail}">
              {{ calculateOverPurchaseRatio(detail) }}
            </el-table-column>
            <el-table-column label="小计" width="90" align="right" v-slot="{row: detail}">
              {{ utils.formatter.money((detail.quantity || 0) * (detail.price || 0), {currency: order.currency}) }}
            </el-table-column>
            <el-table-column label="数量" prop="quantity" width="80" align="right" fixed="right">
              <template #default="{row: detail}">
                <inline-editor v-if="parentRow.isEditing && canEdit" v-model="detail.quantity" type="number" :precision="2" :is-editing="parentRow.isEditing" @change="handleInlineDetailChange(parentRow, detail)"/>
                <span v-else>{{ detail.quantity != null ? utils.formatter.number(detail.quantity, {digits: 2}) : '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="单价" prop="price" width="80" align="right" fixed="right">
              <template #default="{row: detail}">
                <inline-editor v-if="parentRow.isEditing && canEdit" v-model="detail.price" type="number" :precision="2" :is-editing="parentRow.isEditing" @change="handleInlineDetailChange(parentRow, detail)"/>
                <span v-else>{{ detail.price != null ? utils.formatter.money(detail.price, {currency: order.currency}) : '-' }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-table-column>
      <el-table-column label="订单编号" prop="item.salesOrderNo" width="120" v-slot="{row}">
        <sales-order-detail-link v-if="row.item.salesOrderNo" :no="row.item.salesOrderNo"/>
      </el-table-column>
      <el-table-column label="客户订单号" prop="item.salesOrderCustomerOrderNo" width="150"/>
      <el-table-column label="款号" prop="item.salesOrderStyleNo" width="100"/>
      <el-table-column label="物料类别" prop="item.materialCategory" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
      <el-table-column label="物料" width="150" v-slot="{row}">
        <span>{{ getMaterialName(row.item) || '-' }}</span>
      </el-table-column>
      <el-table-column label="需求" prop="item.demandQty" width="70" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="已采" prop="item.acquiredQty" width="70" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="待采" prop="item.pendingQty" width="70" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="采购数量" prop="item.quantity" width="80" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="不含税金额" prop="item.totalAmount" width="110" align="right" v-slot="{row}">
        <span>{{ row.item.totalAmount != null ? utils.formatter.money(row.item.totalAmount, {currency: order.currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="税额" prop="item.taxAmount" width="90" align="right" v-slot="{row}">
        <span>{{ row.item.taxAmount != null ? utils.formatter.money(row.item.taxAmount, {currency: order.currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="含税金额" prop="item.totalAmountWithTax" width="110" align="right" v-slot="{row}">
        <span>{{ row.item.totalAmountWithTax != null ? utils.formatter.money(row.item.totalAmountWithTax, {currency: order.currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="操作" width="100" align="center" fixed="right" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing || !canEdit" size="small"/>
          <el-button type="warning" :icon="Delete" @click="markDeleted(row)" :disabled="!canEdit" size="small"/>
        </el-button-group>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showMaterialPlanSelector" title="选择物料计划" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4 space-y-4">
        <el-form :model="materialPlanFilter" inline label-width="6em">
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
        <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
          <sales-order-detail-link v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
        </el-table-column>
        <el-table-column label="客户订单号" width="120" v-slot="{row}">
          <span>{{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
        </el-table-column>
        <el-table-column label="客户" prop="customer.shortName" width="120"/>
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

  <!-- 供应商物料选择弹窗（单选，带筛选） -->
  <el-dialog v-model="supplierMaterialDialogVisible" title="选择供应商物料" width="900px" :close-on-click-modal="false" :close-on-press-escape="false">
    <div class="mb-3">
      <el-form :model="supplierMaterialFilter" inline label-width="6em">
        <el-form-item label="名称">
          <el-input v-model.trim="supplierMaterialFilter.name" placeholder="物料名称" clearable style="width: 200px"/>
        </el-form-item>
        <el-form-item label="货号">
          <el-input v-model.trim="supplierMaterialFilter.supplierProductNo" placeholder="供应商货号" clearable style="width: 200px"/>
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model.trim="supplierMaterialFilter.specification" placeholder="规格" clearable style="width: 200px"/>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="querySupplierMaterials" :loading="supplierMaterialLoading">查询</el-button>
          <el-button :icon="Undo" @click="resetSupplierMaterialFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-table :data="supplierMaterialGrid.rows"
              border
              height="450"
              highlight-current-row
              row-key="id"
              ref="supplierMaterialTable"
              @current-change="handleSupplierMaterialCurrentChange">
      <el-table-column label="名称" prop="name" min-width="180" show-overflow-tooltip/>
      <el-table-column label="货号" prop="supplierProductNo" width="140" show-overflow-tooltip/>
      <el-table-column label="规格" prop="specification" width="140" show-overflow-tooltip/>
      <el-table-column label="成分" prop="composition" width="140" show-overflow-tooltip/>
      <el-table-column label="幅宽(m)" prop="width" width="100" :formatter="appGridFormatter.onEmpty('-')"/>
      <el-table-column label="克重g/m²" prop="gramWeight" width="110" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="采购单位" prop="unit" width="100" align="center" :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit,true)"/>
      <el-table-column label="转换比率" prop="conversionRate" width="110" align="right" :formatter="appGridFormatter.number(2)"/>
    </el-table>
    <template #footer>
      <div class="flex justify-between items-center">
        <span class="text-gray-600">单击行选中后点击确定</span>
        <div class="flex gap-2">
          <el-button @click="supplierMaterialDialogVisible = false">取消</el-button>
          <el-button type="primary" :disabled="!selectedSupplierMaterial" @click="confirmSupplierMaterialSelect">确定</el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import {computed, ref, toRefs, useTemplateRef, watch} from "vue";
import {Back, Check, Delete, Edit, List, Plan, Refresh, Search, Undo} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto.ts";
import type {MaterialPurchaseItemDto} from "@/application/model/dto/MaterialPurchaseItemDto.ts";
import type {MaterialPurchaseDetailDto} from "@/application/model/dto/MaterialPurchaseDetailDto.ts";
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import utils from "@/framework/util/Utils.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type {TableInstance} from "element-plus";
import {get} from "@vueuse/core";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import supplierMaterialApi from "@/application/api/supplierMaterialApi.ts";
import type SupplierMaterialDto from "@/application/model/dto/SupplierMaterialDto.ts";
import type SupplierMaterialQuery from "@/application/model/query/SupplierMaterialQuery.ts";
import SalesOrderDetailLink from "@/application/view/component/order/SalesOrderDetailLink.vue";
import materialPurchaseOrderUtils from "@/application/service/MaterialPurchaseOrderService.ts";

const props = defineProps<{
  order: MaterialPurchaseOrderDto;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const {order} = toRefs(props)
const canEdit = computed(() => materialPurchaseOrderUtils.canEdit(order.value))
const showMaterialPlanSelector = ref(false)
const materialPlanTable = useTemplateRef<TableInstance>('materialPlanTable')
const materialPlanGrid = useDataGrid<MaterialPlanDto>()
const allMaterialPlans = ref<MaterialPlanDto[]>([])
const materialPlanFilter = ref({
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

const supplierMaterials = ref<SupplierMaterialDto[]>([])
const supplierMaterialLoading = ref(false)
const supplierMaterialDialogVisible = ref(false)
const supplierMaterialFilter = ref<SupplierMaterialQuery>({
  name: '',
  supplierProductNo: '',
  specification: '',
  supplierId: undefined,
  category: undefined,
  status: 'ENABLED'
})
const supplierMaterialGrid = useDataGrid<SupplierMaterialDto>({pageSize: 10})
const supplierMaterialTable = useTemplateRef<TableInstance>('supplierMaterialTable')
const currentSupplierMaterialContext = ref<{ detail: MaterialPurchaseDetailDto; itemRow: EditableItem<MaterialPurchaseItemDto> } | null>(null)
const selectedSupplierMaterial = ref<SupplierMaterialDto | null>(null)
const loadItems = async () => {
  if (!order.value?.id) return
  try {
    loading.startLoading();
    await loadSupplierMaterials()
    const items = await materialPurchaseOrderApi.listItems(order.value.id);
    initial(items);
  } finally {
    loading.finishLoading();
  }
};

const remoteSearchSupplierMaterials = async (keyword: string) => {
  if (!order.value?.supplierId || !order.value?.materialCategory) {
    supplierMaterials.value = []
    return
  }
  try {
    supplierMaterialLoading.value = true
    const result = await supplierMaterialApi.list({
      supplierId: order.value.supplierId,
      category: order.value.materialCategory,
      status: 'ENABLED',
      name: keyword || undefined,
      supplierProductNo: keyword || undefined
    })
    supplierMaterials.value = result || []
  } catch (e) {
    console.error('加载供应商物料失败:', e)
  } finally {
    supplierMaterialLoading.value = false
  }
}

const loadSupplierMaterials = (keyword = '') => remoteSearchSupplierMaterials(keyword)

watch(() => order.value?.id, (newId) => {
  if (newId) {
    loadSupplierMaterials()
    loadItems()
  } else {
    initial([])
  }
}, {immediate: true})

watch(() => [order.value?.supplierId, order.value?.materialCategory], () => {
  loadSupplierMaterials()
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
          if (originalDetails.length !== currentDetails.length) {
            itemsWithDetailChanges.push(item);
          } else {
            // 检查明细内容是否有变化
            const hasChanges = currentDetails.some((cd, idx) => {
              const od = originalDetails[idx];
              return !od || cd.quantity !== od.quantity || cd.price !== od.price || cd.supplierMaterialId !== od.supplierMaterialId;
            });
            if (hasChanges) {
              itemsWithDetailChanges.push(item);
            }
          }
        }
      }
    }
    
    if (itemsWithDetailChanges.length > 0) {
      // 对于有明细更改的项目，也需要保存
      for (const item of itemsWithDetailChanges) {
        if (item.details && item.details.length > 0) {
          // 重新计算费用字段
          calculateItemFromDetails(item)
        }
      }
      if (order.value?.id) {
        const savedItems = await materialPurchaseOrderApi.saveItems(order.value.id, itemsWithDetailChanges);
        XEUtils.merge(itemsWithDetailChanges, savedItems)
      }
    }

    merge()
    Notifier.messageSuccess("采购项目已保存");
    emits('saved')
    await loadItems()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存采购项目失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    loading.finishLoading();
  }
}

const calculateItemFromDetails = (item: MaterialPurchaseItemDto) => {
  if (!item.details || item.details.length === 0) {
    item.quantity = 0
    item.demandQty = 0
    item.acquiredQty = 0
    item.pendingQty = 0
    item.totalAmountWithTax = 0
    item.totalAmount = 0
    item.taxAmount = 0
    return
  }
  
  // 计算采购数量：明细数量求和
  const quantity = item.details.reduce((sum, detail) => {
    return sum + (detail.quantity || 0)
  }, 0)

  // 需求/已采/待采 数量求和
  const demandQty = item.details.reduce((sum, detail) => sum + (detail.demandQty || 0), 0)
  const acquiredQty = item.details.reduce((sum, detail) => sum + (detail.acquiredQty || 0), 0)
  const pendingQty = item.details.reduce((sum, detail) => sum + (detail.pendingQty || 0), 0)
  
  // 计算含税总金额：明细数量*单价求和
  const totalAmountWithTax = item.details.reduce((sum, detail) => {
    const qty = detail.quantity || 0
    const price = detail.price || 0
    return sum + (qty * price)
  }, 0)
  
  // 计算不含税总金额：含税总金额 / (1 + 税率/100)
  const taxRate = (order.value?.taxRate ?? 0) as number
  let totalAmount: number
  let taxAmount: number
  if (taxRate > 0) {
    const divisor = 1 + (taxRate / 100)
    totalAmount = totalAmountWithTax / divisor
    taxAmount = totalAmountWithTax - totalAmount
  } else {
    totalAmount = totalAmountWithTax
    taxAmount = 0
  }
  
  item.quantity = quantity
  item.demandQty = demandQty
  item.acquiredQty = acquiredQty
  item.pendingQty = pendingQty
  item.totalAmountWithTax = totalAmountWithTax
  item.totalAmount = totalAmount
  item.taxAmount = taxAmount
}

const handleInlineDetailChange = (itemRow: EditableItem<MaterialPurchaseItemDto>, _detail: MaterialPurchaseDetailDto) => {
  markChanged(itemRow)
  calculateItemFromDetails(itemRow.item)
}

const calculateDemandConversionQty = (detail: MaterialPurchaseDetailDto): string => {
  const demandQty = detail.demandQty
  const conversionRate = detail.supplierMaterial?.conversionRate
  if (demandQty == null || conversionRate == null || conversionRate === 0) {
    return '-'
  }
  const result = demandQty / conversionRate
  return utils.formatter.number(result, {digits: 2})
}

const calculateOverPurchaseQty = (detail: MaterialPurchaseDetailDto): string => {
  const quantity = detail.quantity
  const demandConversionQty = calculateDemandConversionQtyValue(detail)
  if (quantity == null || demandConversionQty == null) {
    return '-'
  }
  const result = quantity - demandConversionQty
  return utils.formatter.number(result, {digits: 2})
}

const calculateOverPurchaseRatio = (detail: MaterialPurchaseDetailDto): string => {
  const demandConversionQty = calculateDemandConversionQtyValue(detail)
  const overPurchaseQty = calculateOverPurchaseQtyValue(detail)
  if (demandConversionQty == null || demandConversionQty === 0 || overPurchaseQty == null) {
    return '-'
  }
  const result = (overPurchaseQty / demandConversionQty) * 100
  return utils.formatter.number(result, {digits: 2}) + '%'
}

const calculateDemandConversionQtyValue = (detail: MaterialPurchaseDetailDto): number | null => {
  const demandQty = detail.demandQty
  const conversionRate = detail.supplierMaterial?.conversionRate
  if (demandQty == null || conversionRate == null || conversionRate === 0) {
    return null
  }
  return demandQty / conversionRate
}

const calculateOverPurchaseQtyValue = (detail: MaterialPurchaseDetailDto): number | null => {
  const quantity = detail.quantity
  const demandConversionQty = calculateDemandConversionQtyValue(detail)
  if (quantity == null || demandConversionQty == null) {
    return null
  }
  return quantity - demandConversionQty
}

const openSupplierMaterialDialog = (itemRow: EditableItem<MaterialPurchaseItemDto>, detail: MaterialPurchaseDetailDto) => {
  currentSupplierMaterialContext.value = {itemRow, detail}
  supplierMaterialDialogVisible.value = true
  selectedSupplierMaterial.value = null
  const table = get(supplierMaterialTable)
  if (table) {
    // 清空当前行选中
    // @ts-ignore
    table.setCurrentRow(null)
  }
  // 初始化过滤条件
  supplierMaterialFilter.value = {
    name: '',
    supplierProductNo: '',
    specification: '',
    supplierId: order.value?.supplierId || undefined,
    category: itemRow.item.materialCategory || undefined,
    subcategory: detail.material?.subcategory || undefined,
    status: 'ENABLED'
  }
  querySupplierMaterials()
}

const querySupplierMaterials = async () => {
  if (!order.value?.supplierId || !currentSupplierMaterialContext.value?.itemRow.item.materialCategory) {
    supplierMaterials.value = []
    supplierMaterialGrid.updateRows([])
    selectedSupplierMaterial.value = null
    return
  }
  try {
    supplierMaterialLoading.value = true
    supplierMaterialFilter.value.supplierId = order.value.supplierId
    supplierMaterialFilter.value.category = currentSupplierMaterialContext.value.itemRow.item.materialCategory
    supplierMaterialFilter.value.subcategory = currentSupplierMaterialContext.value.detail.material?.subcategory
    const result = await supplierMaterialApi.query(supplierMaterialFilter.value as any, supplierMaterialGrid.pagination)
    supplierMaterialGrid.updatePage(result)
  } catch (e) {
    console.error('查询供应商物料失败:', e)
  } finally {
    supplierMaterialLoading.value = false
  }
}

const resetSupplierMaterialFilter = () => {
  supplierMaterialFilter.value = {
    name: '',
    supplierProductNo: '',
    specification: '',
    supplierId: order.value?.supplierId || undefined,
    category: currentSupplierMaterialContext.value?.itemRow.item.materialCategory || undefined,
    subcategory: currentSupplierMaterialContext.value?.detail.material?.subcategory || undefined,
    status: 'ENABLED'
  }
  querySupplierMaterials()
}

const applySupplierMaterialSelection = (row: SupplierMaterialDto) => {
  if (!currentSupplierMaterialContext.value) return
  const {itemRow, detail} = currentSupplierMaterialContext.value
  detail.supplierMaterialId = row.id
  detail.supplierMaterial = {
    id: row.id,
    name: row.name,
    supplierProductNo: row.supplierProductNo,
    unit: row.unit,
    specification: row.specification,
    composition: row.composition,
    width: row.width,
    gramWeight: row.gramWeight,
    conversionRate: row.conversionRate
  } as any
  // 设置采购数量默认值为需求转换数量
  const demandConversionQty = calculateDemandConversionQtyValue(detail)
  if (demandConversionQty != null && (detail.quantity == null || detail.quantity === 0)) {
    detail.quantity = demandConversionQty
  }
  supplierMaterialDialogVisible.value = false
  markChanged(itemRow)
  calculateItemFromDetails(itemRow.item)
}

const handleSupplierMaterialCurrentChange = (row: SupplierMaterialDto | null) => {
  selectedSupplierMaterial.value = row || null
}

const confirmSupplierMaterialSelect = () => {
  if (!selectedSupplierMaterial.value) {
    Notifier.messageWarning('请选择供应商物料')
    return
  }
  applySupplierMaterialSelection(selectedSupplierMaterial.value)
}
const getRowClass = ({row}: { row: EditableItem<MaterialPurchaseItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const getMaterialName = (item: MaterialPurchaseItemDto): string | undefined => {
  if (item.details && item.details.length > 0) {
    const materialNames = item.details
      .map(d => d.material?.name)
      .filter(name => name)
      .filter((name, index, self) => self.indexOf(name) === index)
    return materialNames.join(', ')
  }
  return undefined
}

const handleAddMaterialPlan = () => {
  if (!canEdit.value) {
    Notifier.messageWarning('采购单已提交，无法添加物料计划')
    return
  }
  if (!order.value?.id) {
    Notifier.messageWarning('请先保存采购订单')
    return
  }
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
  const existingPlanIds = new Set(
    editableItems
      .filter(ei => !ei.isDeleted && ei.item.materialPlanId)
      .map(ei => ei.item.materialPlanId!.toString())
  )

  let filtered = allMaterialPlans.value.filter(plan => {
    const pid = plan.id != null ? plan.id.toString() : ''
    return pid && !existingPlanIds.has(pid)
  })
  
  // 自动使用当前采购单的客户进行筛选
  if (order.value?.customerId) {
    filtered = filtered.filter(plan => plan.customerId === order.value.customerId)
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
    styleNo: '',
    materialName: ''
  }
  applyMaterialPlanFilter()
}

const handleMaterialPlanRowClick = (row: MaterialPlanDto) => {
  get(materialPlanTable)?.toggleRowSelection(row)
}

const handleConfirmMaterialPlanSelect = async () => {
  if (!canEdit.value) {
    Notifier.messageWarning('采购单已提交，无法添加物料计划')
    return
  }
  try {
    const existingPlanIds = new Set(
      editableItems
        .filter(ei => !ei.isDeleted && ei.item.materialPlanId)
        .map(ei => ei.item.materialPlanId!.toString())
    )

    const selectedPlans = materialPlanGrid.selection.filter(plan => {
      const pid = plan.id != null ? plan.id.toString() : ''
      return pid && !existingPlanIds.has(pid)
    })

    if (selectedPlans.length === 0) {
      Notifier.messageWarning('请至少选择一个物料计划')
      return
    }

    for (const plan of selectedPlans) {
      const details: MaterialPurchaseDetailDto[] = []
      
      if (plan.requirements && plan.requirements.length > 0) {
        plan.requirements.forEach(req => {
          // 计算需求转换数量作为默认采购数量
          let defaultQuantity = req.demandQty || 0
          // 如果有供应商物料和转换比率，计算需求转换数量
          // 注意：此时还没有选择供应商物料，所以先使用需求数量，后续选择供应商物料时会自动更新
          details.push({
            materialId: plan.materialId,
            material: plan.material,
            quantity: defaultQuantity,
            price: 0,
            materialRequirementId: req.id,
            salesOrderId: req.salesOrderId,
            salesOrderItemId: req.salesOrderItemId,
            salesOrderItem: req.salesOrderItem,
            salesOrder: req.salesOrder,
            demandQty: req.demandQty,
            acquiredQty: req.acquiredQty,
            pendingQty: req.pendingQty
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
          salesOrderItemId: undefined,
          demandQty: plan.demandQty,
          acquiredQty: plan.acquiredQty,
          pendingQty: plan.pendingQty
        } as MaterialPurchaseDetailDto)
      }
      
      // 从物料计划的销售订单信息中获取订单编号、客户订单号、款号
      let salesOrderNo: string | undefined = undefined
      let salesOrderCustomerOrderNo: string | undefined = undefined
      let salesOrderStyleNo: string | undefined = undefined
      
      if (plan.salesOrder) {
        salesOrderNo = plan.salesOrder.no
        salesOrderCustomerOrderNo = plan.salesOrder.customerOrderNo
        salesOrderStyleNo = plan.salesOrder.styleNo
      } else if (plan.styleNo) {
        salesOrderStyleNo = plan.styleNo
      }
      
      addItem({
        materialPlanId: plan.id?.toString(),
        salesOrderId: plan.salesOrderId,
        materialCategory: plan.material?.category || order.value.materialCategory,
        demandQty: plan.demandQty,
        acquiredQty: plan.acquiredQty,
        pendingQty: plan.pendingQty,
        quantity: 0,
        salesOrderNo: salesOrderNo,
        salesOrderCustomerOrderNo: salesOrderCustomerOrderNo,
        salesOrderStyleNo: salesOrderStyleNo,
        details: details
      } as MaterialPurchaseItemDto)
    }

    Notifier.messageSuccess('添加成功')
    showMaterialPlanSelector.value = false
    materialPlanGrid.clear()
    await loadSupplierMaterials()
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
