<template>
  <app-page v-loading="isLoading">
    <div v-if="remain" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="isLoading" title="生产核料单信息">
        <template #title>
          <app-dict-render :dictionary="SysDictionary.FactoryMaterialRemainStatus" :value="remain.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button :icon="Back" @click="$emit('back')">返回</el-button>
            <el-button :disabled="changedMaterialIds.size === 0" :icon="Save" :loading="isLoading" type="primary" @click="handleSaveChanged">保存</el-button>
            <el-button :disabled="!mergedMaterialItems.length" :icon="Check" :loading="isLoading" type="success" @click="handleSubmit">提交核料单</el-button>
          </el-button-group>
        </template>
        <div v-if="remain">
          <el-form :model="remain" class="pr-8" label-width="6em">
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

      <div class="mt-2">
        <div class="flex items-center justify-between mb-2">
          <div class="font-medium">核料计划（排产）</div>
          <el-button :icon="Add" type="primary" @click="openAddSchedules">添加排产</el-button>
        </div>
        <el-table :data="remain?.remainders || []" border height="280px" row-key="id" show-overflow-tooltip>
            <el-table-column label="排产ID" prop="productionScheduleId" width="90"/>
            <el-table-column label="订单ID" prop="bulkOrderId" width="90"/>
            <el-table-column label="交期" prop="productionSchedule.deliveryDate" width="110"/>
            <el-table-column label="排产数量" prop="productionSchedule.quantity" width="100" align="right"/>
            <el-table-column label="状态" prop="status" width="100" align="center">
              <template #default="{row}">
                <app-tag v-if="row.status" :type="SysDictionary.FactoryMaterialRemainderStatus.findEntry(row.status)?.type">
                  {{ SysDictionary.FactoryMaterialRemainderStatus.findLabel(row.status) }}
                </app-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
          <el-table-column label="操作" width="90" align="center">
            <template #default="{row}">
              <el-button link type="danger" @click="handleRemoveSchedule(row)">删除</el-button>
            </template>
          </el-table-column>
          </el-table>
      </div>

      <div class="mt-3">
        <div class="font-medium mb-2">核料明细（按物料汇总）</div>
        <el-table :data="mergedMaterialItems" border height="420px" row-key="materialId" show-overflow-tooltip>
        <el-table-column label="物料" min-width="260">
          <template #default="{row}">
            <material-cell :material="row.material" show-main/>
          </template>
        </el-table-column>
        <el-table-column label="当前库存数量" prop="receiveQty" width="140" align="right">
          <template #default="{row}">
            <span v-if="row.receiveQty != null">
              {{ utils.formatter.number(row.receiveQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="生产使用数量" prop="consumeQty" width="140" align="right">
          <template #default="{row}">
            <span v-if="row.consumeQty != null">
              {{ utils.formatter.number(row.consumeQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="余料数量" prop="remainQty" width="140" align="right">
          <template #default="{row}">
            <span v-if="row.remainQty != null">
              {{ utils.formatter.number(row.remainQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="实际库存（汇总录入）" width="260" align="right">
          <template #default="{row}">
            <div class="space-y-1">
              <div class="flex items-center justify-end gap-1">
                <span class="text-gray-500 text-sm">基本:</span>
                <rich-cell-editor v-model="row.actualBaseUnitQty" type="number" :precision="4" :is-editing="true" @change="handleActualBaseUnitQtyChange(row)"/>
                <span v-if="row.material?.baseUnit">{{ BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) }}</span>
              </div>
              <div class="flex items-center justify-end gap-1">
                <span class="text-gray-500 text-sm">采购:</span>
                <rich-cell-editor v-model="row.actualPurchaseUnitQty" type="number" :precision="4" :is-editing="true" @change="handleActualPurchaseUnitQtyChange(row)"/>
                <span v-if="row.material?.purchaseUnit">{{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="说明" min-width="220">
          <template #default="{row}">
            <div class="space-y-1">
              <rich-cell-editor v-model="row.businessDescription" type="textarea" :rows="2" :is-editing="true" @change="markChanged(row)"/>
              <rich-cell-editor v-model="row.factoryDescription" type="textarea" :rows="2" :is-editing="true" @change="markChanged(row)"/>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" align="center">
          <template #default="{row}">
            <el-button link type="primary" @click="openMaterialDetail(row.materialId)">明细</el-button>
          </template>
        </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="detailDialogVisible" title="库存明细（按 inventoryId 消耗顺序）" width="1200px">
      <el-table :data="materialDetailItems" border height="520px" row-key="inventoryId" show-overflow-tooltip>
        <el-table-column label="库存ID" prop="inventoryId" width="90"/>
        <el-table-column label="物料" min-width="220">
          <template #default="{row}">
            <material-cell :material="row.material" show-main/>
          </template>
        </el-table-column>
        <el-table-column label="当前库存数量" prop="receiveQty" width="140" align="right">
          <template #default="{row}">
            <span v-if="row.receiveQty != null">
              {{ utils.formatter.number(row.receiveQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="生产使用数量" prop="consumeQty" width="140" align="right">
          <template #default="{row}">
            <span v-if="row.consumeQty != null">
              {{ utils.formatter.number(row.consumeQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="余料数量" prop="remainQty" width="140" align="right">
          <template #default="{row}">
            <span v-if="row.remainQty != null">
              {{ utils.formatter.number(row.remainQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="实际库存数量" width="220" align="right">
          <template #default="{row}">
            <div class="space-y-1 text-right">
              <div v-if="row.actualBaseUnitQty != null">
                <span class="text-gray-500 text-sm">基本: </span>
                {{ utils.formatter.number(row.actualBaseUnitQty, {digits: 4}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
              </div>
              <div v-if="row.actualPurchaseUnitQty != null">
                <span class="text-gray-500 text-sm">采购: </span>
                {{ utils.formatter.number(row.actualPurchaseUnitQty, {digits: 4}) }}{{ row.material?.purchaseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
              </div>
              <span v-if="row.actualBaseUnitQty == null && row.actualPurchaseUnitQty == null">-</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="说明" min-width="220">
          <template #default="{row}">
            <div class="space-y-1">
              <div class="text-gray-600 text-sm">{{ row.businessDescription || '-' }}</div>
              <div class="text-gray-600 text-sm">{{ row.factoryDescription || '-' }}</div>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="addDialogVisible" title="选择排产" width="1100px">
      <div class="mb-2 text-gray-500 text-sm">仅展示：已完成 + 未核料 + 未添加 的排产</div>
      <el-table :data="availableSchedules" border height="480px" row-key="id" @selection-change="handleSelectSchedules">
        <el-table-column type="selection" width="50"/>
        <el-table-column label="排产ID" prop="id" width="90"/>
        <el-table-column label="订单ID" prop="bulkOrderId" width="90"/>
        <el-table-column label="交期" prop="deliveryDate" width="110"/>
        <el-table-column label="排产数量" prop="quantity" width="100" align="right"/>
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
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="selectedScheduleIds.length === 0" @click="confirmAddSchedules">确认添加</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script setup lang="ts">
import {computed, ref} from "vue";
import {Add, Back, Check, FileText, Save} from "@icon-park/vue-next";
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
import type FactoryMaterialRemainderItemDto from "@/application/model/dto/FactoryMaterialRemainderItemDto.ts";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import type UpdateFactoryMaterialRemainMaterialActualCommand from "@/application/model/command/UpdateFactoryMaterialRemainMaterialActualCommand.ts";

const props = defineProps<{ id: number }>()
defineEmits<{ (e: 'back'): void }>()

const isLoading = ref(false)
const remain = ref<FactoryMaterialRemainDto>()

const addDialogVisible = ref(false)
const availableSchedules = ref<ProductionScheduleDto[]>([])
const selectedScheduleIds = ref<number[]>([])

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

const changedMaterialIds = ref<Set<number>>(new Set())
const markChanged = (row: MaterialMergedRow) => {
  changedMaterialIds.value.add(row.materialId)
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

const detailDialogVisible = ref(false)
const currentMaterialId = ref<number>()
const materialDetailItems = computed<FactoryMaterialRemainderItemDto[]>(() => {
  const items = remain.value?.items || []
  if (!currentMaterialId.value) {
    return []
  }
  return items
    .filter(i => i.materialId === currentMaterialId.value)
    .slice()
    .sort((a, b) => (a.inventoryId || 0) - (b.inventoryId || 0))
})

const openMaterialDetail = (materialId: number) => {
  currentMaterialId.value = materialId
  detailDialogVisible.value = true
}

const load = async () => {
  isLoading.value = true
  try {
    remain.value = await factoryMaterialRemainApi.getById(props.id)
  } finally {
    isLoading.value = false
  }
}

const openAddSchedules = async () => {
  addDialogVisible.value = true
  selectedScheduleIds.value = []
  availableSchedules.value = await factoryMaterialRemainApi.listAvailableSchedules(props.id)
}

const handleSelectSchedules = (rows: ProductionScheduleDto[]) => {
  selectedScheduleIds.value = rows.filter(r => r.id != null).map(r => r.id!)
}

const confirmAddSchedules = async () => {
  try {
    await Notifier.messageConfirm('确认添加所选排产到核料单吗？')
    isLoading.value = true
    remain.value = await factoryMaterialRemainApi.addSchedules(props.id, selectedScheduleIds.value)
    addDialogVisible.value = false
    Notifier.messageSuccess('添加成功')
  } catch (e) {
    Notifier.messageError((e as Error).message || '添加失败')
  } finally {
    isLoading.value = false
  }
}

const handleRemoveSchedule = async (row: any) => {
  try {
    if (!row?.productionScheduleId) {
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
    if (changedMaterialIds.value.size > 0) {
      await Notifier.messageConfirm('存在未保存的实际库存录入，是否先保存？')
      await handleSaveChanged()
    }
    await Notifier.messageConfirm('确认提交核料单吗？提交后将变更库存并锁定排产。')
    isLoading.value = true
    remain.value = await factoryMaterialRemainApi.submit(props.id)
    Notifier.messageSuccess('提交成功')
  } catch (e) {
    Notifier.messageError((e as Error).message || '提交失败')
  } finally {
    isLoading.value = false
  }
}

const handleSaveChanged = async () => {
  if (!remain.value?.id) {
    return
  }
  const rows = mergedMaterialItems.value.filter(r => changedMaterialIds.value.has(r.materialId))
  if (rows.length === 0) {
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
    Notifier.messageSuccess('保存成功')
  } finally {
    isLoading.value = false
  }
}

load()
</script>

