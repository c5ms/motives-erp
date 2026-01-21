<template>
  <app-page v-loading="isLoading">
    <div v-if="remain" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="isLoading" title="生产核料单信息">
        <template #buttons>
          <el-button-group>
            <el-button :icon="Back" type="primary" @click="handleBack">返回</el-button>
            <el-button v-if="permissions.submit()" :icon="Check" :loading="isLoading" type="success" @click="handleSubmit">提交</el-button>
            <el-button v-if="permissions.revoke()" :icon="Undo" :loading="isLoading" type="warning" @click="handleRevoke">撤销</el-button>
            <el-button v-if="permissions.delete()" :icon="Delete" :loading="isLoading" type="danger" @click="handleDelete">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="remain">
          <el-form :model="remain" class="pr-24" label-width="10em">
            <div class="grid grid-cols-4">
              <el-form-item label="工厂">
                <span>{{ remain.factory?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item label="客户">
                <span>{{ remain.customer?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item label="款号">
                <span>{{ remain.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="状态">
                <app-dict-render :dictionary="SysDictionary.FactoryMaterialRemainStatus" :value="remain.status"/>
              </el-form-item>
              <el-form-item class="col-span-4" label="备注">
                <span>{{ remain.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <app-panel :icon="TableFile" title="核料排产">
        <template #buttons>
          <el-button :icon="Add" :loading="isLoading" type="primary" :disabled="!canOperateSchedules" @click="openAddSchedules">添加排产</el-button>
        </template>
        <el-table :data="remain?.remainders || []" border row-key="id" show-overflow-tooltip>
            <el-table-column label="排产ID" prop="productionScheduleId" width="90"/>
            <el-table-column v-slot="{row}" label="订单编号" width="120">
              <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
              <span v-else-if="row.bulkOrderId">{{ row.bulkOrderId }}</span>
              <span v-else>-</span>
            </el-table-column>
            <el-table-column v-slot="{row}" label="客户订单号" width="150">
              <span v-if="row.bulkOrder?.customerOrderNo">
                {{ row.bulkOrder.customerOrderNo }}{{ row.bulkOrder.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
              </span>
              <span v-else>-</span>
            </el-table-column>
            <el-table-column v-slot="{row}" label="合同编号" width="140">
              <production-contract-link v-if="row.productionSchedule?.contractId" :contract-id="row.productionSchedule.contractId" :contract-no="row.productionSchedule.contractNo">
                {{ row.productionSchedule.contractNo || '-' }}
              </production-contract-link>
              <span v-else class="text-gray-400">-</span>
            </el-table-column>
            <el-table-column :formatter="formatRemainScheduleDeliveryDate" align="center" label="交期" width="110"/>
            <el-table-column :formatter="formatRemainScheduleQty" align="right" label="排产数量" width="100"/>
          <el-table-column label="操作" width="90" align="center" fixed="right">
            <template #default="{row}">
              <el-button link type="danger" :disabled="!canOperateSchedules" @click="handleRemoveSchedule(row)">删除</el-button>
            </template>
          </el-table-column>
          </el-table>
      </app-panel>

      <app-panel :icon="TableFile" title="核料明细">
        <template #buttons>
          <el-button v-if="isEditingAll" :icon="Check" :loading="isLoading" type="success" @click="handleSaveChanged">保存</el-button>
          <el-button v-if="!isEditingAll && canEditRemain" :icon="Edit" :loading="isLoading" type="primary" @click="startEditAll">编辑</el-button>
          <el-button v-if="isEditingAll" :icon="Back" :loading="isLoading" type="primary" @click="handleCancelEdit">取消</el-button>
        </template>
        <el-table :data="mergedMaterialItems" border row-key="materialId" show-overflow-tooltip>
        <el-table-column label="物料" min-width="260">
          <template #default="{row}">
            <material-cell :material="row.material" show-main/>
          </template>
        </el-table-column>
        <el-table-column label="领料数量" prop="receiveQty" width="140" align="right">
          <template #default="{row}">
            <span v-if="row.receiveQty != null">
              {{ utils.formatter.number(row.receiveQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + unitLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="理论消耗数量" prop="consumeQty" width="140" align="right">
          <template #default="{row}">
            <span v-if="row.consumeQty != null">
              {{ utils.formatter.number(row.consumeQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + unitLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="理论剩余数量" prop="remainQty" width="140" align="right">
          <template #default="{row}">
            <span v-if="row.remainQty != null">
              {{ utils.formatter.number(row.remainQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + unitLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column v-slot="{row}" label="实际剩余数量" width="220" align="right">
          <div class="space-y-1">
            <div class="flex items-center justify-end gap-1">
              <span class="text-gray-500 text-sm">基本:</span>
              <rich-cell-editor v-model="row.actualBaseUnitQty" type="number" :precision="4" :is-editing="isEditingMaterial(row)" @change="handleActualBaseUnitQtyChange(row)"/>
              <span v-if="row.material?.baseUnit">{{ unitLabel(row.material.baseUnit) }}</span>
            </div>
            <div class="flex items-center justify-end gap-1">
              <span class="text-gray-500 text-sm">采购:</span>
              <rich-cell-editor v-model="row.actualPurchaseUnitQty" type="number" :precision="4" :is-editing="isEditingMaterial(row)" @change="handleActualPurchaseUnitQtyChange(row)"/>
              <span v-if="row.material?.purchaseUnit">{{ unitLabel(row.material.purchaseUnit) }}</span>
            </div>
          </div>
        </el-table-column>
        <el-table-column v-slot="{row}" label="说明" min-width="260">
          <div class="space-y-1">
            <div class="flex gap-2 items-start">
              <span class="text-gray-500 text-sm w-20 shrink-0">业务情况</span>
              <rich-cell-editor v-model="row.businessDescription" type="textarea" :rows="2" :is-editing="isEditingMaterial(row)" @change="markChanged(row)"/>
            </div>
            <div class="flex gap-2 items-start">
              <span class="text-gray-500 text-sm w-20 shrink-0">工厂情况</span>
              <rich-cell-editor v-model="row.factoryDescription" type="textarea" :rows="2" :is-editing="isEditingMaterial(row)" @change="markChanged(row)"/>
            </div>
          </div>
        </el-table-column>
        </el-table>
      </app-panel>
    </div>
    <el-dialog v-model="addDialogVisible" title="选择排产" width="900px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4 flex justify-between items-center">
        <el-button type="primary" :icon="Refresh" :loading="addScheduleGrid.isLoading" @click="loadAvailableSchedules">刷新</el-button>
      </div>
      <el-table
        ref="addScheduleTable"
        row-key="id"
        border
        height="280px"
        :data="addScheduleGrid.rows"
        show-overflow-tooltip
        empty-text="暂无可选择的排产"
        @selection-change="(selection: ProductionScheduleDto[])=>addScheduleGrid.select(selection)"
        @row-click="handleAvailableScheduleRowClick"
      >
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="排产ID" prop="id" width="90"/>
        <el-table-column v-slot="{row}" label="订单编号" width="120">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          <span v-else-if="row.bulkOrderId">{{ row.bulkOrderId }}</span>
          <span v-else>-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="客户订单号" width="150">
          <span v-if="row.bulkOrder?.customerOrderNo">
            {{ row.bulkOrder.customerOrderNo }}{{ row.bulkOrder.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
          </span>
          <span v-else>-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="合同编号" width="140">
          <production-contract-link v-if="row.contractId" :contract-id="row.contractId" :contract-no="row.contractNo">
            {{ row.contractNo || '-' }}
          </production-contract-link>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column :formatter="formatAvailableScheduleDeliveryDate" align="center" label="交期" width="110"/>
        <el-table-column :formatter="formatAvailableScheduleQty" align="right" label="排产数量" width="100"/>
        <el-table-column label="核料状态" prop="materialRemainderStatus" width="100" align="center">
          <template #default="{row}">
            <app-tag v-if="row.materialRemainderStatus" :type="SysDictionary.ProductionScheduleMaterialRemainderStatus.findEntry(row.materialRemainderStatus)?.type">
              {{ SysDictionary.ProductionScheduleMaterialRemainderStatus.findLabel(row.materialRemainderStatus) }}
            </app-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ addScheduleGrid.selection.length }} 个排产</span>
          <div class="flex gap-2">
            <el-button @click="addDialogVisible = false">取消</el-button>
            <el-button type="primary" :disabled="addScheduleGrid.selection.length === 0" @click="confirmAddSchedules">确定 ({{ addScheduleGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-page>
</template>

<script setup lang="ts">
import {computed, ref, useTemplateRef, watch} from "vue";
import {Add, Back, Check, Delete, Edit, FileText, Refresh, TableFile, Undo} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppTag from "@/framework/component/AppTag.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import factoryMaterialRemainApi from "@/application/api/factoryMaterialRemainApi.ts";
import type FactoryMaterialRemainDto from "@/application/model/dto/FactoryMaterialRemainDto.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import type UpdateFactoryMaterialRemainMaterialActualCommand from "@/application/model/command/UpdateFactoryMaterialRemainMaterialActualCommand.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import ProductionContractLink from "@/application/view/support/link/ProductionContractLink.vue";
import FactoryMaterialRemainService from "@/application/service/FactoryMaterialRemainService.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import {get} from "@vueuse/core";

const props = defineProps<{ id: number }>()
const emits = defineEmits<{ (e: 'back'): void; (e: 'saved'): void; (e: 'deleted'): void }>()

const isLoading = ref(false)
const remain = ref<FactoryMaterialRemainDto>()

const formatRemainScheduleDeliveryDate = (row: any) => row?.productionSchedule?.deliveryDate ? utils.formatter.date(row.productionSchedule.deliveryDate) : '-'
const formatRemainScheduleQty = (row: any) => row?.productionSchedule?.quantity != null ? utils.formatter.number(row.productionSchedule.quantity, {digits: 0}) : '-'
const formatAvailableScheduleDeliveryDate = (row: any) => row?.deliveryDate ? utils.formatter.date(row.deliveryDate) : '-'
const formatAvailableScheduleQty = (row: any) => row?.quantity != null ? utils.formatter.number(row.quantity, {digits: 0}) : '-'

const permissions = {
  submit() {
    return !!remain.value?.id && FactoryMaterialRemainService.canSubmit(remain.value)
  },
  revoke() {
    return !!remain.value?.id && FactoryMaterialRemainService.canRevoke(remain.value)
  },
  delete() {
    return !!remain.value?.id && FactoryMaterialRemainService.canDelete(remain.value)
  }
}

const addDialogVisible = ref(false)
const addScheduleGrid = useDataGrid<ProductionScheduleDto>()
const addScheduleTable = useTemplateRef<{toggleRowSelection: (row: ProductionScheduleDto) => void}>('addScheduleTable')

type MaterialMergedRow = {
  materialId: number;
  material?: MaterialVo;
  receiveQty?: number;
  consumeQty?: number;
  remainQty?: number;
  actualBaseUnitQty?: number;
  actualPurchaseUnitQty?: number;
  businessDescription?: string;
  factoryDescription?: string;
}

const mergedMaterialItems = computed<MaterialMergedRow[]>(() => {
  const items = remain.value?.items || []
  const map = new Map<number, MaterialMergedRow>()
  for (const it of items) {
    const materialId = it.materialId
    if (!materialId) {
      continue
    }
    const prev = map.get(materialId) || {materialId, material: it.material}
    prev.material = prev.material || it.material
    prev.receiveQty = (prev.receiveQty || 0) + (it.receiveQty || 0)
    prev.consumeQty = (prev.consumeQty || 0) + (it.consumeQty || 0)
    prev.remainQty = (prev.remainQty || 0) + (it.remainQty || 0)
    prev.actualBaseUnitQty = (prev.actualBaseUnitQty || 0) + (it.actualBaseUnitQty || 0)
    prev.actualPurchaseUnitQty = (prev.actualPurchaseUnitQty || 0) + (it.actualPurchaseUnitQty || 0)
    prev.businessDescription = prev.businessDescription || it.businessDescription
    prev.factoryDescription = prev.factoryDescription || it.factoryDescription
    map.set(materialId, prev)
  }
  return Array.from(map.values())
})

const isEditingAll = ref(false)
const changedMaterialIds = ref<Set<number>>(new Set())
const originalMaterialData = ref<Map<number, MaterialMergedRow>>(new Map())

const unitLabel = (code?: string) => {
  if (!code) {
    return ''
  }
  return BizDictionary.MaterialUnit.findLabel(code) || code
}

const canEditRemain = computed(() => {
  return (remain.value?.status === 'PENDING' || remain.value?.status === 'REVOKED') && mergedMaterialItems.value.length > 0
})

const canOperateSchedules = computed(() => {
  return remain.value?.status === 'PENDING' || remain.value?.status === 'REVOKED'
})

const markChanged = (row: MaterialMergedRow) => {
  changedMaterialIds.value.add(row.materialId)
}

const isEditingMaterial = (row: MaterialMergedRow) => {
  return isEditingAll.value && canEditRemain.value
}

const startEditAll = () => {
  if (!canEditRemain.value) {
    Notifier.messageWarning('核料单已提交，不可编辑')
    return
  }
  isEditingAll.value = true
  originalMaterialData.value.clear()
  mergedMaterialItems.value.forEach(row => {
    originalMaterialData.value.set(row.materialId, {
      materialId: row.materialId,
      actualBaseUnitQty: row.actualBaseUnitQty,
      actualPurchaseUnitQty: row.actualPurchaseUnitQty,
      businessDescription: row.businessDescription,
      factoryDescription: row.factoryDescription
    })
  })
}

const handleCancelEdit = async () => {
  if (changedMaterialIds.value.size > 0) {
    await Notifier.messageConfirm('您对核料明细有更改未保存，您确认要取消编辑吗？')
  }
  isEditingAll.value = false
  changedMaterialIds.value.clear()
  if (remain.value && originalMaterialData.value.size > 0) {
    mergedMaterialItems.value.forEach(row => {
      const original = originalMaterialData.value.get(row.materialId)
      if (original) {
        row.actualBaseUnitQty = original.actualBaseUnitQty
        row.actualPurchaseUnitQty = original.actualPurchaseUnitQty
        row.businessDescription = original.businessDescription
        row.factoryDescription = original.factoryDescription
      }
    })
    originalMaterialData.value.clear()
  }
}

const handleActualBaseUnitQtyChange = (row: MaterialMergedRow) => {
  markChanged(row)
  if (row.actualBaseUnitQty == null || !row.material?.conversionRate || row.material.conversionRate <= 0) {
    return
  }
  const purchaseQty = row.actualBaseUnitQty / row.material.conversionRate
  row.actualPurchaseUnitQty = Number(purchaseQty.toFixed(4))
}

const handleActualPurchaseUnitQtyChange = (row: MaterialMergedRow) => {
  markChanged(row)
  if (row.actualPurchaseUnitQty == null || !row.material?.conversionRate || row.material.conversionRate <= 0) {
    return
  }
  const baseQty = row.actualPurchaseUnitQty * row.material.conversionRate
  row.actualBaseUnitQty = Number(baseQty.toFixed(4))
}

const load = async () => {
  isLoading.value = true
  try {
    remain.value = await factoryMaterialRemainApi.getById(props.id)
  } finally {
    isLoading.value = false
  }
}

const loadAvailableSchedules = async () => {
  try {
    addScheduleGrid.startLoading()
    const rows = await factoryMaterialRemainApi.listAvailableSchedules(props.id)
    addScheduleGrid.updateRows(rows || [])
  } finally {
    addScheduleGrid.finishLoading()
  }
}

const openAddSchedules = async () => {
  if (!canOperateSchedules.value) {
    Notifier.messageWarning('核料单已提交，不可操作核料计划')
    return
  }
  addDialogVisible.value = true
}

const handleAvailableScheduleRowClick = (row: ProductionScheduleDto) => {
  get(addScheduleTable)?.toggleRowSelection(row)
}

const confirmAddSchedules = async () => {
  try {
    const scheduleIds = addScheduleGrid.selection.map(s => s.id!).filter(id => id != null)
    if (scheduleIds.length === 0) {
      Notifier.messageWarning('请选择要添加的排产')
      return
    }
    await Notifier.messageConfirm('确认添加所选排产到核料单吗？')
    isLoading.value = true
    remain.value = await factoryMaterialRemainApi.addSchedules(props.id, scheduleIds)
    addDialogVisible.value = false
    Notifier.messageSuccess('添加成功')
  } catch (e) {
    // 错误消息由全局错误处理统一显示
  } finally {
    isLoading.value = false
  }
}

const handleRemoveSchedule = async (row: any) => {
  try {
    if (!row?.productionScheduleId) {
      return
    }
    if (!canOperateSchedules.value) {
      Notifier.messageWarning('核料单已提交，不可操作核料计划')
      return
    }
    await Notifier.messageConfirm('确认删除该排产吗？删除后将恢复排产为未核料，并重建核料明细。')
    isLoading.value = true
    remain.value = await factoryMaterialRemainApi.removeSchedules(props.id, [row.productionScheduleId])
    Notifier.messageSuccess('删除成功')
  } catch (e) {
    Notifier.messageError((e as Error).message || '删除失败')
  } finally {
    isLoading.value = false
  }
}

const handleSubmit = async () => {
  try {
    if (!remain.value?.id) {
      return
    }
    if (!FactoryMaterialRemainService.canSubmit(remain.value)) {
      Notifier.messageWarning('核料单状态不允许提交')
      return
    }
    if (changedMaterialIds.value.size > 0) {
      await Notifier.messageConfirm('存在未保存的实际库存录入，是否先保存？')
      await handleSaveChanged()
    }
    await Notifier.messageConfirm('确认提交核料单吗？提交后将变更库存并锁定排产。')
    isLoading.value = true
    remain.value = await factoryMaterialRemainApi.submit(props.id)
    Notifier.messageSuccess('提交成功')
    emits('saved')
  } catch (e) {
    Notifier.messageError((e as Error).message || '提交失败')
  } finally {
    isLoading.value = false
  }
}

const handleRevoke = async () => {
  try {
    if (!remain.value?.id) {
      return
    }
    if (!FactoryMaterialRemainService.canRevoke(remain.value)) {
      Notifier.messageWarning('核料单状态不允许撤销')
      return
    }
    await Notifier.messageConfirm('确认撤销核料单吗？撤销后将退回库存并解锁排产。')
    isLoading.value = true
    remain.value = await factoryMaterialRemainApi.revoke(props.id)
    Notifier.messageSuccess('撤销成功')
    emits('saved')
  } catch (e) {
    Notifier.messageError((e as Error).message || '撤销失败')
  } finally {
    isLoading.value = false
  }
}

const handleDelete = async () => {
  try {
    if (!remain.value?.id) {
      return
    }
    if (!permissions.delete()) {
      Notifier.messageWarning('当前状态不允许删除')
      return
    }
    await Notifier.messageConfirm('确认删除该生产核料单吗？')
    isLoading.value = true
    await factoryMaterialRemainApi.delete(props.id)
    Notifier.messageSuccess('删除成功')
    emits('deleted')
    emits('back')
  } catch (e) {
    Notifier.messageError((e as Error).message || '删除失败')
  } finally {
    isLoading.value = false
  }
}

const handleBack = () => {
  emits('back')
}

const handleSaveChanged = async () => {
  if (!remain.value?.id) {
    return
  }
  const rows = mergedMaterialItems.value.filter(r => changedMaterialIds.value.has(r.materialId))
  if (rows.length === 0) {
    if (isEditingAll.value) {
      isEditingAll.value = false
      originalMaterialData.value.clear()
    }
    return
  }
  isLoading.value = true
  try {
    const commands: UpdateFactoryMaterialRemainMaterialActualCommand[] = rows.map(r => ({
      materialId: r.materialId,
      actualBaseUnitQty: r.actualBaseUnitQty,
      actualPurchaseUnitQty: r.actualPurchaseUnitQty,
      businessDescription: r.businessDescription,
      factoryDescription: r.factoryDescription
    }))
    remain.value = await factoryMaterialRemainApi.batchUpdateMaterialActual(props.id, commands)
    changedMaterialIds.value.clear()
    isEditingAll.value = false
    originalMaterialData.value.clear()
    Notifier.messageSuccess('保存成功')
  } finally {
    isLoading.value = false
  }
}

load()

watch(() => addDialogVisible.value, (show) => {
  if (show) {
    loadAvailableSchedules()
  } else {
    addScheduleGrid.clear()
  }
})
</script>

