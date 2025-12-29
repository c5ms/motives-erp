<template>
  <app-panel :icon="List">
    <template #title>
      <span v-if="isAccessory">辅料清单</span>
      <span v-if="isFabric">面料清单</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing" :disabled="BulkPlanService.isClosed(props.plan)">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addNew()" :disabled="BulkPlanService.isClosed(props.plan)">添加</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="ImportAndExport">同款导入（开发中）</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无面料项目" :row-class-name="getRowClass" @row-dblclick="(row:EditableItem<BulkMaterialDto>)=>{if(!BulkPlanService.isClosed(props.plan)) handleStartEdit(row)}" native-scrollbar key="item.id">
      <el-table-column label="#" width="60" prop="item.id" :formatter="appGridFormatter.onEmpty('新')" fixed="left" v-slot="{row}">
        <app-array-editor-state :item="row"/>
        <span> {{ row.item.id }}</span>
      </el-table-column>
      <el-table-column label="部位" width="120" v-slot="{row}" fixed="left">
        <inline-editor type="textarea" border :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" v-model="row.item.part" @change="markChanged(row)" CLASS="h-18 line-clamp-3"/>
      </el-table-column>
      <el-table-column label="物料" width="200" v-slot="{row}" fixed="left">
        <div>
          <inline-edit-property label="物料">
            <material-select v-if="row.isEditing && !BulkPlanService.isClosed(props.plan)" v-model="row.item.materialId" :category="props.category" @select="mat=>handleSelectMat( row,mat)"/>
            <span v-else>{{ row.item.material?.name || '-' }}</span>
          </inline-edit-property>
          <inline-edit-property label="规格">
            <inline-editor :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" v-model="row.item.specification" @change="markChanged(row)"/>
          </inline-edit-property>
        </div>
      </el-table-column>
      <el-table-column label="成分" width="200" v-slot="{row}">
        <inline-editor type="textarea" border :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" v-model="row.item.composition" @change="markChanged(row)" CLASS="h-18 line-clamp-3"/>
      </el-table-column>
      <el-table-column label="参数" width="200" v-slot="{row}" v-if="false">
        <inline-edit-property label="幅宽">
          <inline-editor :is-editing="row.isEditing" v-model="row.item.width" @change="markChanged(row)"/>
        </inline-edit-property>
        <inline-edit-property label="克重">
          <inline-editor :is-editing="row.isEditing" type="number" :precision="2" v-model="row.item.gramWeight" @change="markChanged(row)"/>
        </inline-edit-property>
      </el-table-column>
      <el-table-column label="配置" width="360" v-slot="{row}">
        <div class="flex space-x-1">
          <div class="flex-1">
            <inline-edit-property label="用量">
              <div class="flex items-center space-x-1">
                <inline-editor :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" type="number" :disabled="row.item.isConsumptionSeparated || BulkPlanService.isClosed(props.plan)" v-model="row.item.consumption" @change="markChanged(row)">
                  <template #suffix>
                    <app-dict-render :dictionary="BizDictionary.MaterialUnit" v-if="row.item.material" :value="row.item.material.unit" plain/>
                  </template>
                </inline-editor>
                <el-checkbox v-model="row.item.isConsumptionSeparated" :disabled="!row.isEditing || BulkPlanService.isClosed(props.plan)" @change="markChanged(row)">分量</el-checkbox>
              </div>
            </inline-edit-property>
            <inline-edit-property label="损耗">
              <div class="flex items-center space-x-1">
                <inline-editor :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" type="number" v-model="row.item.lossRate" @change="markChanged(row)"/>
                <span>%</span>
              </div>
            </inline-edit-property>
          </div>
          <div class="flex-1">
            <inline-edit-property label="颜色">
              <div class="flex  items-center space-x-1">
                <inline-editor :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)"
                               :disabled="row.item.isColorSeparated || BulkPlanService.isClosed(props.plan)"
                               v-model="row.item.color"
                               @change="markChanged(row)"/>
                <el-checkbox v-model="row.item.isColorSeparated" :disabled="!row.isEditing || BulkPlanService.isClosed(props.plan)" @change="markChanged(row)">分色</el-checkbox>
              </div>
            </inline-edit-property>
            <inline-edit-property label="尺码" >
              <div class="flex  items-center space-x-1" v-if="isAccessory">
                <inline-editor :is-editing="row.isEditing && !BulkPlanService.isClosed(props.plan)" :disabled="row.item.isSizeSeparated || !isAccessory || BulkPlanService.isClosed(props.plan)" v-model="row.item.size" @change="markChanged(row)"/>
                <el-checkbox v-model="row.item.isSizeSeparated" :disabled="!row.isEditing || !isAccessory || BulkPlanService.isClosed(props.plan)" @change="markChanged(row)">分码</el-checkbox>
              </div>
              <div v-else class="text-gray-300">
                不支持
              </div>
            </inline-edit-property>
          </div>
        </div>
      </el-table-column>
      <el-table-column label="配色" align="center" label-class-name="bg-blue-100">
        <div v-if="props.plan.colors?.length==0">无订单可配置</div>
        <el-table-column v-for="(color) in props.plan.colors" :label="color" width="80" v-slot="{row}">
          <inline-editor :is-editing="row.isEditing && row.item.isColorSeparated && !BulkPlanService.isClosed(props.plan)"
                         type="textarea"
                         border
                         CLASS="h-18 line-clamp-3"
                         @input="(value)=>handleConfigColor(row,value as string,color)"
                         :display="readConfigColor(row, color)"/>

        </el-table-column>
      </el-table-column>
      <el-table-column label="配码" align="center" label-class-name="bg-blue-100" v-if="isAccessory">
        <div v-if="props.plan.sizes?.length==0">无订单可配置</div>
        <el-table-column v-for="(size) in props.plan.sizes" :label="size" width="80" v-slot="{row}">
          <inline-editor :is-editing="row.isEditing && row.item.isSizeSeparated && !BulkPlanService.isClosed(props.plan)"
                         type="textarea"
                         border
                         CLASS="h-18 line-clamp-3"
                         @input="(value)=>handleConfigSize(row,value as string,size)"
                         :display="readConfigSize(row, size)"/>
        </el-table-column>
      </el-table-column>
      <el-table-column label="用量" align="center" label-class-name="bg-green-100">
        <div v-if="props.plan.sizes?.length==0">无订单可配置</div>
        <el-table-column v-for="(size) in props.plan.sizes" :label="size" width="80" v-slot="{row}">
          <inline-editor :is-editing="row.isEditing && row.item.isConsumptionSeparated && !BulkPlanService.isClosed(props.plan)"
                         type="number"
                         border
                         :precision="2"
                         CLASS="h-18 line-clamp-3"
                         @input="(value)=>handleConfigConsumption(row,value as number,size)"
                         :display="readConfigConsumption(row, size)"/>
        </el-table-column>
      </el-table-column>
      <el-table-column label="采购" width="180" header-align="center" v-slot="{row}">
        <inline-edit-property label="方式">
          <app-dict-select v-if="row.isEditing" :dictionary="SysDictionary.BulkMaterialAcquireType" v-model="row.item.acquireType" clearable placeholder="请选择获取方式" @change="markChanged(row)"/>
          <app-dict-render v-else :dictionary="SysDictionary.BulkMaterialAcquireType" :value="row.item.acquireType" plain/>
        </inline-edit-property>
        <inline-edit-property label="进展">
          <div class="space-x-1">
            <app-dict-render :dictionary="SysDictionary.BulkMaterialStatus" :value="row.item.status"/>
            <app-dict-render :dictionary="SysDictionary.BulkMaterialProgress" :value="row.item.progress"/>
          </div>
        </inline-edit-property>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" v-slot="{row}" fixed="right">
        <el-button-group>
          <el-button type="success" :icon="Check" @click="handleSubmit(row)" :loading="loading.isLoading" v-if="!isAnyEditing && BulkMaterialService.canSubmit(row.item)" :disabled="BulkPlanService.isClosed(props.plan)"/>
          <el-button type="danger" :icon="Close" @click="handleRevoke(row)" :loading="loading.isLoading" v-if="!isAnyEditing && BulkMaterialService.canRevoke(row.item)" :disabled="BulkPlanService.isClosed(props.plan)"/>
          <el-button type="primary" :icon="Edit" @click="handleStartEdit(row)" :disabled="row.isEditing || !BulkMaterialService.canEdit(row.item) || BulkPlanService.isClosed(props.plan)"/>
          <el-button type="warning" :icon="Delete" @click="handleDelete(row)" :disabled="!BulkMaterialService.canDelete(row.item) || BulkPlanService.isClosed(props.plan)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {Back, Check, Close, Delete, Edit, ImportAndExport, List, Plus} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import type BulkMaterialDto from "@/application/model/dto/BulkMaterialDto.ts";
import bulkPlanApi from "@/application/api/bulkPlanApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import MaterialSelect from "@/application/view/component/select/MaterialSelect.vue";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import {computed} from "vue";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import BulkMaterialService from "@/application/service/BulkMaterialService.ts";
import BulkMaterialAcquireType from "@/application/model/enums/BulkMaterialAcquireType.ts";
import BulkMaterialProgress from "@/application/model/enums/BulkMaterialProgress.ts";
import BulkMaterialStatus from "@/application/model/enums/BulkMaterialStatus.ts";
import InlineEditProperty from "@/application/view/component/common/InlineEditProperty.vue";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BulkPlanService from "@/application/service/BulkPlanService.ts";

const props = defineProps<{
  plan: BulkPlanDto;
  category: string
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const materials = computed(() => {
  return props.category === MaterialCategory.FABRIC.name
    ? props.plan.fabrics || []
    : props.plan.accessories || []
})

const isAccessory = computed(() => props.category === MaterialCategory.ACCESSORY.name)
const isFabric = computed(() => props.category === MaterialCategory.FABRIC.name)


const {
  markChanged,
  markDeleted,
  startEdit,
  endEdit,
  startEditAll,
  addItem,
  getChangedItems,
  merge,
  restore,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<BulkMaterialDto>(materials)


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
      await bulkPlanApi.deleteMaterials(ids)
    }

    if (changed.length > 0) {
      const savedMaterials = await bulkPlanApi.saveMaterials(props.plan.id!, changed);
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
  markChanged(row)
}


const handleSubmit = async (row: EditableItem<BulkMaterialDto>) => {
  if (!row.item.id) {
    Notifier.messageWarning('请先保存物料后再提交')
    return
  }
  try {
    await Notifier.messageConfirm('确认提交该物料吗？')
    loading.startLoading()
    const submittedMaterial = await bulkPlanApi.submitMaterial(row.item.id!)
    XEUtils.merge(row.item, submittedMaterial)
    Notifier.messageSuccess('物料提交成功')
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const handleRevoke = async (row: EditableItem<BulkMaterialDto>) => {
  if (!row.item.id) {
    Notifier.messageWarning('物料ID不存在')
    return
  }
  try {
    await Notifier.messageConfirm('确认撤销该物料吗？')
    loading.startLoading()
    const revokedMaterial = await bulkPlanApi.revokeMaterial(row.item.id!)
    XEUtils.merge(row.item, revokedMaterial)
    Notifier.messageSuccess('物料撤销成功')
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const handleStartEdit = (row: EditableItem<BulkMaterialDto>) => {
  if (!BulkMaterialService.canEdit(row.item)) {
    Notifier.messageWarning('只有草稿和撤销状态的物料可以编辑')
    return
  }
  startEdit(row)
}

const handleDelete = (row: EditableItem<BulkMaterialDto>) => {
  if (!BulkMaterialService.canDelete(row.item)) {
    Notifier.messageWarning('只有草稿状态的物料可以删除')
    return
  }
  markDeleted(row)
}

const addNew = () => {
  addItem({
    category: props.category,
    lossRate: 3,
    colors: [],
    sizes: [],
    status: BulkMaterialStatus.DRAFT.name,
    acquireType: BulkMaterialAcquireType.SELF_PURCHASE.name,
    progress: BulkMaterialProgress.PENDING.name
  } as BulkMaterialDto);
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
