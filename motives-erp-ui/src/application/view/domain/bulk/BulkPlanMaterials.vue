<template>
  <app-panel :icon="List" s>
    <template #title>
      <div class="space-x-2">
        <span>物料清单</span>
        <app-dict-render :dictionary="SysDictionary.BulkPlanMaterialStatus" :value="props.plan.materialPlanStatus"/>
      </div>
    </template>
    <template #buttons>
      <div class="space-x-1 inline-block">
        <el-button-group>
          <el-button type="primary" :loading="loading.isLoading" :icon="Save" @click="saveAll()" v-if="isAnyEditing" :disabled="BulkPlanService.isClosed(props.plan)">保存全部</el-button>
          <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消修改</el-button>
        </el-button-group>
        <el-button-group>
          <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addFabric()" :disabled="BulkPlanService.isClosed(props.plan)">添加面料</el-button>
          <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addAccessory()" :disabled="BulkPlanService.isClosed(props.plan)">添加辅料</el-button>
          <el-button type="primary" :loading="loading.isLoading" :icon="ImportAndExport" disabled>同款导入</el-button>
        </el-button-group>
        <el-button type="success" :loading="loading.isLoading" :icon="CheckOne" @click="handleSubmitMaterials" :disabled="BulkPlanService.isClosed(props.plan)">提交</el-button>
      </div>
    </template>
    <el-table :data="editableItems"
              border
              empty-text="暂无物料项目"
              :row-class-name="getRowClass"
              @row-dblclick="(row:EditableItem<BulkMaterialDto>)=>{ handleStartEdit(row)}"
              native-scrollbar
              cell-class-name="app-rich-cell"
              key="item.id">
      <el-table-column label="#" width="60" prop="item.id" :formatter="appGridFormatter.onEmpty('新')" fixed="left" v-slot="{row}">
        <span> {{ row.item.id }}</span>
      </el-table-column>
      <el-table-column label="类型" width="50" align="center" v-slot="{row}" fixed="left">
        <div class="h-18 line-clamp-3">
          <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.item.category" plain/>
        </div>
      </el-table-column>
      <el-table-column label="部位" width="150" v-slot="{row}" fixed="left">
        <inline-editor type="textarea" class="h-32 line-clamp-4" border :is-editing="row.isEditing " v-model="row.item.part" @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column label="描述" width="200" v-slot="{row}" fixed="left">
        <el-descriptions border :column="2" label-width="3em">
          <el-descriptions-item label="描述" :span="2">
            <inline-editor :is-editing="row.isEditing" v-model="row.item.name" @change="markChanged(row)"/>
          </el-descriptions-item>
          <el-descriptions-item label="状态" :span="2">
            <div class="space-x-1">
              <app-dict-render :dictionary="SysDictionary.BulkMaterialStatus" :value="row.item.status"/>
              <app-dict-render :dictionary="SysDictionary.BulkMaterialProgress" :value="row.item.progress"/>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="配置" :span="2">
            <div class="grid grid-cols-2">
              <el-checkbox v-model="row.item.isSkuBased" :disabled="!row.isEditing" @change="markChanged(row)">分用料</el-checkbox>
              <el-checkbox v-model="row.item.isConsumptionSeparated" :disabled="!row.isEditing" @change="markChanged(row)">分用量</el-checkbox>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="损耗">
            <inline-editor :is-editing="row.isEditing" type="number" v-model="row.item.lossRate" @change="markChanged(row)" suffix="%"/>
          </el-descriptions-item>
        </el-descriptions>
      </el-table-column>
      <el-table-column label="单耗" width="140" v-slot="{row}">
        <el-descriptions border :column="1" label-width="5em">

          <el-descriptions-item label="技术单耗">
            <inline-editor :disabled="row.item.isConsumptionSeparated"
                           :is-editing="row.isEditing "
                           type="number"
                           v-model="row.item.consumption"
                           @change="markChanged(row)"
                           :suffix="BizDictionary.MaterialUnit.findLabel(row.item.material?.baseUnit)!">
            </inline-editor>
          </el-descriptions-item>
          <el-descriptions-item label="采购单耗">
            todo
          </el-descriptions-item>
          <el-descriptions-item label="大货单耗">
            todo
          </el-descriptions-item>
        </el-descriptions>
      </el-table-column>
      <el-table-column label="物料" width="200" v-slot="{row}">
        <material-cell v-if="!row.item.isSkuBased"
                       v-model:material="row.item.material"
                       show-id
                       show-header
                       show-composition
                       show-supplier-material-no
                       show-price
                       show-color
                       show-spec
                       border
                       :filterCategory="row.item.category"
                       :editable="row.isEditing "
                       :use-quick-select="row.isEditing"
                       @select="(mat: MaterialDto)=>handleSelectMat( row,mat)"/>
      </el-table-column>
      <el-table-column label="分用料" align="center" v-if="props.plan?.skus?.length||0 > 0">
        <el-table-column v-for="(sku) in props.plan.skus" :label="sku.code" :key="sku.code" width="160">
          <template #header>
            <div class="text-xs rounded border border-gray-200 bg-orange-50 p-1">
              <div v-if="sku.customerOrderNo">订单：{{ sku.customerOrderNo }}</div>
              <div v-if="sku.garmentColor">颜色：{{ sku.garmentColor }}</div>
              <div v-if="sku.garmentSize">尺码：{{ sku.garmentSize }}</div>
              <div v-if="sku.totalQuantity">件数：{{ sku.totalQuantity }}</div>
            </div>
          </template>
          <template #default="{row}">
            <bulk-material-sku-config-cell v-if="row.item.isSkuBased"
                                           :sku-config="getSkuConfig(row, sku.code)!"
                                           :is-editing="row.isEditing"
                                           :category="row.item.category"
                                           @change="(mat?: MaterialDto)=>handleSkuConfigChange(row, sku, mat)"/>
            <div v-if="!row.item.isSkuBased" class="text-gray-300">
              <material-cell :material="row.item.material"
                             :filterCategory="row.item.category"
                             show-header
                             show-id
                             show-composition
                             show-supplier-material-no
                             show-price
                             show-color
                             show-spec
                             border
                             @select="(mat: MaterialDto)=>handleSelectMat( row,mat)"/>
            </div>
          </template>
        </el-table-column>
      </el-table-column>
      <el-table-column label="分用量" align="center" label-class-name="bg-green-100">
        <div v-if="props.plan.sizes?.length==0">无订单可配置</div>
        <el-table-column v-for="(size) in props.plan.sizes" :key="size.size" :label="size.size" width="100">
          <template #header>
            <div class="text-xs rounded border border-gray-200 bg-cyan-50 p-1">
              <div>尺码：{{ size.size }}</div>
              <div>件数：{{ size.quantity }}</div>
            </div>
          </template>
          <template #default="{row}">
            <inline-editor :is-editing="row.isEditing && row.item.isConsumptionSeparated "
                           type="number"
                           border
                           class="h-26 line-clamp-4"
                           :precision="2"
                           @input="(value)=>handleConfigConsumption(row,value as number,size.size)"
                           :display="readConfigConsumption(row, size.size)"/>
          </template>
        </el-table-column>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" v-slot="{row}" fixed="right" v-if="!BulkPlanService.isClosed(props.plan)">
        <app-array-editor-state :item="row"/>
        <div>&nbsp;</div>
        <el-button-group >
          <el-button type="success" :icon="CheckOne" @click="handleConfirmMaterial(row)" :loading="loading.isLoading" :disabled="!BulkMaterialService.canSubmit(row.item)" v-if="!isAnyEditing"/>
          <el-button type="warning" :icon="CloseOne" @click="handleRevokeMaterial(row)" :loading="loading.isLoading" :disabled="!BulkMaterialService.canRevoke(row.item)" v-if="!isAnyEditing"/>
          <el-button type="danger" :icon="Delete" @click="handleDeleteMaterial(row)" :disabled="!BulkMaterialService.canDelete(row.item)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {Back, CheckOne, CloseOne, Delete, ImportAndExport, List, Plus, Save} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import type BulkMaterialDto from "@/application/model/dto/BulkMaterialDto.ts";
import bulkMaterialApi from "@/application/api/bulkMaterialApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import InlineEditor from "@/application/view/common/InlineEditor.vue";
import BulkMaterialService from "@/application/service/BulkMaterialService.ts";
import BulkMaterialAcquireType from "@/application/model/enums/BulkMaterialAcquireType.ts";
import BulkMaterialProgress from "@/application/model/enums/BulkMaterialProgress.ts";
import BulkMaterialStatus from "@/application/model/enums/BulkMaterialStatus.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BulkPlanService from "@/application/service/BulkPlanService.ts";
import bulkPlanApi from "@/application/api/bulkPlanApi.ts";
import type BulkPlanSkuDto from "@/application/model/dto/BulkPlanSkuDto.ts";
import BulkMaterialSkuConfigCell from "@/application/view/domain/bulk/support/BulkMaterialSkuConfigCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";

const props = defineProps<{
  plan: BulkPlanDto;
}>()

const loading = useLoading()
const emits = defineEmits(['saved', 'submitted'])

const {
  markChanged,
  markDeleted,
  startEdit,
  endEdit,
  startEditAll,
  addItem,
  deleteItem,
  getChangedItems,
  merge,
  restore,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<BulkMaterialDto>(props.plan.materials!)


const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对物料项目有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()

    const {deleted, changed} = getChangedItems()

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await bulkMaterialApi.deleteMaterials(ids)
    }

    if (changed.length > 0) {
      const savedMaterials = await bulkMaterialApi.saveMaterials(props.plan.id!, changed);
      XEUtils.merge(changed!, savedMaterials)
    }

    emits('saved')
    merge()
    Notifier.messageSuccess("条目已保存")
  } finally {
    loading.finishLoading();
  }
}

const handleSelectMat = (row: EditableItem<BulkMaterialDto>, mat: MaterialDto) => {
  row.item.material = mat
  row.item.materialId = mat.id
  markChanged(row)
}

const handleConfirmMaterial = async (row: EditableItem<BulkMaterialDto>) => {
  if (!row.item.id) {
    Notifier.messageWarning('请先保存物料后再提交')
    return
  }
  try {
    await Notifier.messageConfirm('确认提交该物料吗？')
    loading.startLoading()
    const submittedMaterial = await bulkMaterialApi.confirmMaterial(row.item.id!)
    row.merge(submittedMaterial)
    Notifier.messageSuccess('物料提交成功')
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const handleRevokeMaterial = async (row: EditableItem<BulkMaterialDto>) => {
  if (!row.item.id) {
    Notifier.messageWarning('物料ID不存在')
    return
  }
  try {
    await Notifier.messageConfirm('确认撤销该物料吗？')
    loading.startLoading()
    const revokedMaterial = await bulkMaterialApi.revokeMaterial(row.item.id!)
    row.merge(revokedMaterial)
    Notifier.messageSuccess('物料撤销成功')
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const handleStartEdit = (row: EditableItem<BulkMaterialDto>) => {
  if (BulkPlanService.isClosed(props.plan)) {
    return;
  }
  if (!BulkMaterialService.canEdit(row.item)) {
    Notifier.messageWarning('只有草稿和撤销状态的物料可以编辑')
    return
  }
  startEdit(row)
}

const handleDeleteMaterial = async (row: EditableItem<BulkMaterialDto>) => {
  if (!row.item.id) {
    deleteItem(row)
    return
  }
  try {
    await Notifier.messageConfirm('确认删除该物料吗？')
    loading.startLoading()
    await bulkMaterialApi.deleteMaterials([row.item.id])
    deleteItem(row)
    Notifier.messageSuccess('物料删除成功')
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const addFabric = () => {
  addItem({
    category: MaterialCategory.FABRIC.name,
    lossRate: 3,
    isSkuBased: false,
    skuConfigs: [],
    consumptions: [],
    status: BulkMaterialStatus.DRAFT.name,
    acquireType: BulkMaterialAcquireType.SELF_PURCHASE.name,
    progress: BulkMaterialProgress.PENDING.name
  } as BulkMaterialDto);
}

const addAccessory = () => {
  addItem({
    category: MaterialCategory.ACCESSORY.name,
    lossRate: 3,
    isSkuBased: false,
    skuConfigs: [],
    consumptions: [],
    status: BulkMaterialStatus.DRAFT.name,
    acquireType: BulkMaterialAcquireType.SELF_PURCHASE.name,
    progress: BulkMaterialProgress.PENDING.name
  } as BulkMaterialDto);
}

const handleSubmitMaterials = async () => {
  try {
    await Notifier.messageConfirm('确认提交物料需求吗？')
    loading.startLoading()
    await bulkPlanApi.submitMaterials(props.plan.id!)
    Notifier.messageSuccess('物料需求计算完成')
    emits('submitted')
  } finally {
    loading.finishLoading()
  }
}

const getSkuConfig = (row: EditableItem<BulkMaterialDto>, skuCode: string | undefined) => {
  if (!skuCode) return undefined
  if (!row.item.skuConfigs) {
    row.item.skuConfigs = []
  }
  let config = row.item.skuConfigs.find(c => c.skuCode === skuCode)
  if (!config) {
    config = {
      skuCode: skuCode,
      materialId: undefined
    }
    row.item.skuConfigs.push(config)
  }
  return config
}

const handleSkuConfigChange = (row: EditableItem<BulkMaterialDto>, sku: BulkPlanSkuDto, mat?: MaterialDto | null) => {
  markChanged(row)
}

const handleConfigConsumption = (row: EditableItem<BulkMaterialDto>, materialConsumption: number, garmentSize: string) => {
  markChanged(row)
  if (!row.item.consumptions) {
    row.item.consumptions = []
  }
  const cfg = row.item.consumptions.filter(item => item.garmentSize === garmentSize)[0]
  if (!cfg) {
    row.item.consumptions.push({
      garmentSize,
      materialConsumption: materialConsumption
    })
    return
  }
  cfg.materialConsumption = materialConsumption
}

const readConfigConsumption = (row: EditableItem<BulkMaterialDto>, garmentSize: string) => {
  if (!row.item.isConsumptionSeparated) {
    return row.item.consumption
  }
  if (!row.item.consumptions) {
    row.item.consumptions = []
  }
  const cfg = row.item.consumptions.filter(item => item.garmentSize === garmentSize)[0]
  if (!cfg) {
    row.item.consumptions.push({
      garmentSize,
      materialConsumption: undefined
    })
    return
  }
  return cfg.materialConsumption || ''
}

const getRowClass = ({row}: { row: EditableItem<BulkMaterialDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>
