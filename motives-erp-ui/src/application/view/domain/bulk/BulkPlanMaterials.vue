<template>
  <app-panel :icon="List" s>
    <template #title>
      <div class="space-x-2">
        <span>物料清单</span>
        <app-dict-render :dictionary="SysDictionary.BulkPlanMaterialStatus" :value="props.plan.materialPlanStatus"/>
        todo ： 目前无法表现出：供应商，客户物料编码，品质描述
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
    <el-table :data="editableItems" border empty-text="暂无物料项目" :row-class-name="getRowClass" @row-dblclick="(row:EditableItem<BulkMaterialDto>)=>{ handleStartEdit(row)}" native-scrollbar key="item.id">
      <el-table-column label="#" width="60" prop="item.id" :formatter="appGridFormatter.onEmpty('新')" fixed="left" v-slot="{row}">
        <span> {{ row.item.id }}</span>
      </el-table-column>
      <el-table-column label="类型" width="50" align="center" v-slot="{row}" fixed="left">
        <div class="h-18 line-clamp-3">
          <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.item.category" plain/>
        </div>
      </el-table-column>
      <el-table-column label="部位描述" width="150" v-slot="{row}" fixed="left">
        <inline-editor type="textarea" class="h-26 line-clamp-3" border :is-editing="row.isEditing " v-model="row.item.part" @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column label="物料要求" width="300" v-slot="{row}" fixed="left">
        <inline-property label="物料描述">
          <inline-editor :is-editing="row.isEditing" v-model="row.item.name" @change="markChanged(row)"/>
        </inline-property>
        <inline-property label="采购物料">
          <material-select v-if="row.isEditing" v-model="row.item.materialId" :category="row.item.category" @change="(mat: MaterialDto)=>handleSelectMat( row,mat)"/>
          <div v-else>{{ row.item.material?.name }}</div>
        </inline-property>
        <inline-property label="配置要求">
          <div class="grid grid-cols-4">
            <el-checkbox v-model="row.item.isColorSeparated" :disabled="!row.isEditing" @change="markChanged(row)">分色</el-checkbox>
            <el-checkbox v-model="row.item.isSizeSeparated" :disabled="!row.isEditing" @change="markChanged(row)" v-if="row.item.category === MaterialCategory.ACCESSORY.name">分码</el-checkbox>
            <el-checkbox v-model="row.item.isConsumptionSeparated" :disabled="!row.isEditing" @change="markChanged(row)" >分量</el-checkbox>
          </div>
        </inline-property>
      </el-table-column>
      <el-table-column label="技术配置" width="250" v-slot="{row}">
        <inline-property label="单耗">
          <div class="grid grid-cols-2 space-x-2">
            <div class="flex">
              <div class="w-18 pr-2">损耗</div>
              <inline-editor :is-editing="row.isEditing" type="number" v-model="row.item.lossRate" @change="markChanged(row)" suffix="%"/>
            </div>
            <div class="flex" v-if="!row.item.isConsumptionSeparated">
              <div class="w-18 text-right pr-2">用量</div>
              <inline-editor :disabled="row.item.isConsumptionSeparated" :is-editing="row.isEditing " type="number" v-model="row.item.consumption" @change="markChanged(row)">
                <template #suffix>
                  <app-dict-render :dictionary="BizDictionary.MaterialUnit" v-if="row.item.material" :value="row.item.material.baseUnit" plain/>
                </template>
              </inline-editor>
            </div>
          </div>
        </inline-property>
        <inline-property label="颜色">
          <inline-editor v-if="!row.item.isColorSeparated" :disabled="row.item.isColorSeparated" :is-editing="row.isEditing" v-model="row.item.color" @change="markChanged(row)"/>
        </inline-property>
        <inline-property label="尺码">
          <inline-editor v-if="!row.item.isSizeSeparated && row.item.category === MaterialCategory.ACCESSORY.name" :disabled="row.item.isSizeSeparated" :is-editing="row.isEditing " v-model="row.item.size" @change="markChanged(row)"/>
        </inline-property>
      </el-table-column>
      <el-table-column label="配色" align="center">
        <div v-if="props.plan.colors?.length==0">无订单可配置</div>
        <el-table-column v-for="(color) in props.plan.colors" :label="color" width="120" v-slot="{row}">
          <inline-editor :is-editing="row.isEditing && row.item.isColorSeparated "
                         border
                         type="textarea"
                         class="h-26 line-clamp-4"
                         @input="(value)=>handleConfigColor(row,value as string,color)"
                         :display="readConfigColor(row, color)"/>

        </el-table-column>
      </el-table-column>
      <el-table-column label="配码" align="center">
        <div v-if="props.plan.sizes?.length==0">无订单可配置</div>
        <el-table-column v-for="(size) in props.plan.sizes" :label="size" width="120" v-slot="{row}">
          <inline-editor :is-editing="row.isEditing && row.item.isSizeSeparated "
                         v-if="row.item.category === MaterialCategory.ACCESSORY.name"
                         border
                         type="textarea"
                         class="h-26 line-clamp-4"
                         @input="(value)=>handleConfigSize(row,value as string,size)"
                         :display="readConfigSize(row, size)"/>
        </el-table-column>
      </el-table-column>
      <el-table-column label="分量" align="center" label-class-name="bg-green-100">
        <div v-if="props.plan.sizes?.length==0">无订单可配置</div>
        <el-table-column v-for="(size) in props.plan.sizes" :label="size" width="80" v-slot="{row}">
          <inline-editor :is-editing="row.isEditing && row.item.isConsumptionSeparated "
                         type="number"
                         border
                         class="h-26 line-clamp-4"
                         :precision="2"
                         @input="(value)=>handleConfigConsumption(row,value as number,size)"
                         :display="readConfigConsumption(row, size)"/>
        </el-table-column>
      </el-table-column>
      <el-table-column label="状态" width="150" header-align="center" v-slot="{row}">
        <inline-property label="来源">
          <inline-editor :is-editing="row.isEditing">
            <template #input>
              <select class=" border border-gray-200 outline-0 w-full p-0.5" v-model="row.item.acquireType" @change="markChanged(row)">
                <option v-for="(item) in SysDictionary.BulkMaterialAcquireType.entries" :key="item.code" :value="item.code">
                  {{ item.label }}
                </option>
              </select>
            </template>
            <template #display>
              <app-dict-render :dictionary="SysDictionary.BulkMaterialAcquireType" :value="row.item.acquireType" plain/>
            </template>
          </inline-editor>
        </inline-property>
        <inline-property label="确认">
          <div class="space-x-1">
            <app-dict-render :dictionary="SysDictionary.BulkMaterialStatus" :value="row.item.status"/>
          </div>
        </inline-property>
        <inline-property label="采购">
          <div class="space-x-1">
            <app-dict-render :dictionary="SysDictionary.BulkMaterialProgress" :value="row.item.progress"/>
          </div>
        </inline-property>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" v-slot="{row}" fixed="right">
        <div>
          <app-array-editor-state :item="row"/>
          <el-button-group>
            <el-button type="success" :icon="CheckOne" @click="handleConfirmMaterial(row)" :loading="loading.isLoading" v-if="!isAnyEditing && BulkMaterialService.canSubmit(row.item)" :disabled=" BulkPlanService.isClosed(props.plan)"/>
            <el-button type="warning" :icon="CloseOne" @click="handleRevokeMaterial(row)" :loading="loading.isLoading" v-if="!isAnyEditing && BulkMaterialService.canRevoke(row.item)" :disabled="BulkPlanService.isClosed(props.plan)"/>
            <el-button type="danger" :icon="Delete" @click="handleDeleteMaterial(row)" :disabled="!BulkMaterialService.canDelete(row.item)"/>
          </el-button-group>
        </div>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {Back, Check, CheckOne, CloseOne, Delete, ImportAndExport, List, Plus, Save} from "@icon-park/vue-next";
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
import MaterialSelect from "@/application/view/support/select/MaterialSelect.vue";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import {computed} from "vue";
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
import InlineProperty from "@/application/view/common/InlineProperty.vue";
import bulkPlanApi from "@/application/api/bulkPlanApi.ts";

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
} = useArrayEditor<BulkMaterialDto>(props.plan.materials)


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
    colors: [],
    sizes: [],
    status: BulkMaterialStatus.DRAFT.name,
    acquireType: BulkMaterialAcquireType.SELF_PURCHASE.name,
    progress: BulkMaterialProgress.PENDING.name
  } as BulkMaterialDto);
}

const addAccessory = () => {
  addItem({
    category: MaterialCategory.ACCESSORY.name,
    lossRate: 3,
    colors: [],
    sizes: [],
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

const handleConfigColor = (row: EditableItem<BulkMaterialDto>, materialColor: string, garmentColor: string) => {
  markChanged(row)
  const cfg = row.item.colors?.filter(item => item.garmentColor === garmentColor)[0]
  if (!cfg) {
    row.item.colors?.push({
      garmentColor,
      materialColor: materialColor
    })
    return
  }
  cfg.materialColor = materialColor
}

const readConfigColor = (row: EditableItem<BulkMaterialDto>, garmentColor: string) => {
  if (!row.item.isColorSeparated) {
    return row.item.color
  }
  const cfg = row.item.colors?.filter(item => item.garmentColor === garmentColor)[0]
  if (!cfg) {
    row.item.colors?.push({
      garmentColor,
      materialColor: ''
    })
    return
  }
  return cfg.materialColor || ''
}

const handleConfigSize = (row: EditableItem<BulkMaterialDto>, materialSize: string, garmentSize: string) => {
  markChanged(row)
  if (!row.item.sizes) {
    row.item.sizes = []
  }
  const cfg = row.item.sizes.filter(item => item.garmentSize === garmentSize)[0]
  if (!cfg) {
    row.item.sizes.push({
      garmentSize,
      materialSize: materialSize
    })
    return
  }
  cfg.materialSize = materialSize
}

const readConfigSize = (row: EditableItem<BulkMaterialDto>, garmentSize: string) => {
  if (!row.item.isSizeSeparated) {
    return row.item.size
  }
  if (!row.item.sizes) {
    row.item.sizes = []
  }
  const cfg = row.item.sizes.filter(item => item.garmentSize === garmentSize)[0]
  if (!cfg) {
    row.item.sizes.push({
      garmentSize,
      materialSize: ''
    })
    return
  }
  return cfg.materialSize || ''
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
