<template>
  <app-panel :icon="List">
    <template #title>
      <span v-if="isAccessory">辅料清单</span>
      <span v-if="isFabric">面料清单</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <!--      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing">编辑</el-button>-->
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addNew()">添加</el-button>
    </template>

    <el-table :data="editableItems" border empty-text="暂无面料项目" :row-class-name="getRowClass" @row-dblclick="(row:EditableItem<SalesOrderMaterialDto>)=>startEdit(row)" native-scrollbar key="item.id">
      <el-table-column label="ID" width="100" prop="item.id" :formatter="appGridFormatter.onEmpty('新')" fixed="left" v-slot="{row}">
        <el-descriptions :column="1" border label-width="4em">
          <el-descriptions-item label="ID" label-align="right">
            {{ row.item.id }}
          </el-descriptions-item>
          <el-descriptions-item label="操作" label-align="right">
            <app-array-editor-state :item="row"/>
          </el-descriptions-item>
        </el-descriptions>
      </el-table-column>
      <el-table-column label="部位" width="60" v-slot="{row}" fixed="left">
        <inline-editor type="textarea" :is-editing="row.isEditing" v-model="row.item.part" @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column label="物料" width="200" v-slot="{row}" fixed="left">
        <el-descriptions :column="1" border label-width="4em">
          <el-descriptions-item label="物料" label-align="right" :class-name="!row.item.materialId?'bg-red-200':''">
            <material-select v-if="row.isEditing" v-model="row.item.materialId" :category="props.category" @change="mat=>handleSelectMat( row,mat)"/>
            <span v-else class="font-bold text-blue-600">{{ row.item.material?.name || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="分类" label-align="right">
            <app-dict-render :dictionary="bizDictionary.FabricType" v-if="isFabric && row.item.material" :value="row.item.material!.subcategory" plain/>
            <app-dict-render :dictionary="bizDictionary.AccessoryType" v-if="isAccessory && row.item.material" :value="row.item.material!.subcategory" plain/>
          </el-descriptions-item>
        </el-descriptions>
      </el-table-column>
      <el-table-column label="规格" width="200" v-slot="{row}">
        <div class="flex space-x-1">
          <el-descriptions :column="1" border label-width="4em" class="flex-3">
            <el-descriptions-item label="规格" label-align="right">
              <inline-editor :is-editing="row.isEditing" v-model="row.item.specification" @change="markChanged(row)"/>
            </el-descriptions-item>
            <el-descriptions-item label="成分" label-align="right">
              <inline-editor :is-editing="row.isEditing" v-model="row.item.composition" @change="markChanged(row)"/>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </el-table-column>
      <el-table-column label="参数" width="200" v-slot="{row}" v-if="isFabric">
        <el-descriptions :column="1" border label-width="4em" class="flex-2">
          <el-descriptions-item label="幅宽" label-align="right">
            <inline-editor :is-editing="row.isEditing" v-model="row.item.width" @change="markChanged(row)"/>
          </el-descriptions-item>
          <el-descriptions-item label="克重" label-align="right">
            <inline-editor :is-editing="row.isEditing" type="number" :precision="2" v-model="row.item.gramWeight" @change="markChanged(row)"/>
          </el-descriptions-item>
        </el-descriptions>
      </el-table-column>
      <el-table-column label="配置" width="360" v-slot="{row}">
        <div class="flex space-x-1">
          <el-descriptions :column="1" border label-width="4em" class="flex-5">
            <el-descriptions-item label="单耗" label-align="right">
              <div class="flex items-center space-x-1">
                <inline-editor :is-editing="row.isEditing" type="number" :disabled="row.item.isConsumptionSeparated" v-model="row.item.consumption" @change="markChanged(row)"/>
                <app-dict-render :dictionary="bizDictionary.MaterialUnit" v-if="row.item.material" :value="row.item.material.unit" plain/>
                <el-checkbox v-model="row.item.isConsumptionSeparated" :disabled="!row.isEditing " @change="markChanged(row)">分量</el-checkbox>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="损耗" label-align="right">
              <div class="flex items-center space-x-1">
                <inline-editor :is-editing="row.isEditing" type="number" v-model="row.item.lossRate" @change="markChanged(row)"/>
                <span>%</span>
              </div>
            </el-descriptions-item>
          </el-descriptions>
          <el-descriptions :column="1" border label-width="4em" class="flex-5">
            <el-descriptions-item label="颜色" label-align="right">
              <div class="flex  items-center space-x-1">
                <inline-editor :is-editing="row.isEditing"
                               :disabled="row.item.isColorSeparated"
                               v-model="row.item.color"
                               @change="markChanged(row)"/>
                <el-checkbox v-model="row.item.isColorSeparated" :disabled="!row.isEditing " @change="markChanged(row)">分色</el-checkbox>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="尺码" label-align="right">
              <div class="flex  items-center space-x-1">
                <inline-editor :is-editing="row.isEditing" :disabled="row.item.isSizeSeparated || !isAccessory" v-model="row.item.size" @change="markChanged(row)"/>
                <el-checkbox v-model="row.item.isSizeSeparated" :disabled="!row.isEditing || !isAccessory " @change="markChanged(row)">分码</el-checkbox>
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </el-table-column>
      <el-table-column label="配色" align="center" label-class-name="bg-blue-100">
        <div v-if="props.execution.colors?.length==0">无订单可配置</div>
        <el-table-column v-for="(color) in props.execution.colors" :label="color" width="80" v-slot="{row}">
          <inline-editor :is-editing="row.isEditing && row.item.isColorSeparated"
                         @input="(value)=>handleConfigColor(row,value as string,color)"
                         :display="readConfigColor(row, color)"/>

        </el-table-column>
      </el-table-column>
      <el-table-column label="配码" align="center" label-class-name="bg-blue-100">
        <div v-if="props.execution.sizes?.length==0">无订单可配置</div>
        <el-table-column v-for="(size) in props.execution.sizes" :label="size" width="80" v-slot="{row}">
          <inline-editor :is-editing="row.isEditing && row.item.isSizeSeparated"
                         @input="(value)=>handleConfigSize(row,value as string,size)"
                         :display="readConfigSize(row, size)"/>
        </el-table-column>
      </el-table-column>
      <el-table-column label="单耗" align="center" label-class-name="bg-green-100">
        <div v-if="props.execution.sizes?.length==0">无订单可配置</div>
        <el-table-column v-for="(size) in props.execution.sizes" :label="size" width="80" v-slot="{row}">
          <inline-editor :is-editing="row.isEditing && row.item.isConsumptionSeparated"
                         type="number"
                         :precision="2"
                         @input="(value)=>handleConfigConsumption(row,value as number,size)"
                         :display="readConfigConsumption(row, size)"/>
        </el-table-column>
      </el-table-column>
      <el-table-column label="获取" width="180" align="center" v-slot="{row}">
        <el-descriptions :column="1" border label-width="4em" class="flex-2">
          <el-descriptions-item label="方式" label-align="right">
            <app-dict-select v-if="row.isEditing" :dictionary="SysDictionary.SalesOrderMaterialAcquireType" v-model="row.item.acquireType" clearable placeholder="请选择获取方式" @change="markChanged(row)"/>
            <app-dict-render v-else :dictionary="SysDictionary.SalesOrderMaterialAcquireType" :value="row.item.acquireType" plain/>
          </el-descriptions-item>
          <el-descriptions-item label="进展" label-align="right">
            <div class="space-x-1">
              <app-dict-render :dictionary="SysDictionary.SalesOrderMaterialStatus" :value="row.item.status"/>
              <app-dict-render :dictionary="SysDictionary.SalesOrderMaterialProgress" :value="row.item.progress"/>
            </div>
          </el-descriptions-item>
        </el-descriptions>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" v-slot="{row}" fixed="right">
        <el-button-group>
          <el-button type="success" :icon="Check" @click="handleSubmit(row)" :loading="loading.isLoading" v-if="!isAnyEditing && SalesOrderMaterialService.canSubmit(row.item)"/>
          <el-button type="warning" :icon="Undo" @click="handleRevoke(row)" :loading="loading.isLoading" v-if="!isAnyEditing && SalesOrderMaterialService.canRevoke(row.item)"/>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing"/>
          <el-button type="warning" :icon="Delete" @click="markDeleted(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {Back, Check, Delete, Edit, List, Plus, Undo} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto.ts";
import type {SalesOrderMaterialDto} from "@/application/model/dto/SalesOrderMaterialDto.ts";
import salesOrderExecutionApi from "@/application/api/salesOrderExecutionApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import MaterialSelect from "@/application/view/component/select/MaterialSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import type {MaterialDto} from "@/application/model/dto/MaterialDto.ts";
import {computed, ref} from "vue";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import SalesOrderMaterialService from "@/application/service/SalesOrderMaterialService.ts";
import SalesOrderMaterialAcquireType from "@/application/model/enums/SalesOrderMaterialAcquireType.ts";
import SalesOrderMaterialProgress from "@/application/model/enums/SalesOrderMaterialProgress.ts";
import SalesOrderExecutionStatus from "@/application/model/enums/SalesOrderExecutionStatus.ts";
import AppStateBar from "@/framework/component/AppStateBar.vue";
import Message from "@/framework/util/Message.ts";
import {Exception} from "@/framework/util/Exception.ts";

const props = defineProps<{
  execution: SalesOrderExecutionDto;
  category: string
}>()

const message=ref<Message>()
const loading = useLoading()
const emits = defineEmits(['saved'])
const materials = computed(() => {
  return props.category === MaterialCategory.FABRIC.name
    ? props.execution.fabrics || []
    : props.execution.accessories || []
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
} = useArrayEditor<SalesOrderMaterialDto>(materials)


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
      await salesOrderExecutionApi.deleteMaterials(props.execution.id!, ids)
    }

    if (changed.length > 0) {
      const savedMaterials = await salesOrderExecutionApi.saveMaterials(props.execution.id!, changed);
      XEUtils.merge(changed!, savedMaterials)
    }

    emits('saved')
    merge()
    Notifier.messageSuccess("条目已保存")
  } finally {
    loading.finishLoading();
  }
}

const handleSelectMat = (row: EditableItem<SalesOrderMaterialDto>, mat: MaterialDto) => {
  row.item.material = mat
  markChanged(row)
}


const handleSubmit = async (row: EditableItem<SalesOrderMaterialDto>) => {
  if (!row.item.id) {
    Notifier.messageWarning('请先保存物料后再提交')
    return
  }
  try {
    await Notifier.messageConfirm('确认提交该物料吗？')
    loading.startLoading()
    const submittedMaterial = await salesOrderExecutionApi.submitMaterial(row.item.id!)
    XEUtils.merge(row.item, submittedMaterial)
    Notifier.messageSuccess('物料提交成功')
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const handleRevoke = async (row: EditableItem<SalesOrderMaterialDto>) => {
  if (!row.item.id) {
    Notifier.messageWarning('物料ID不存在')
    return
  }
  try {
    await Notifier.messageConfirm('确认撤销该物料吗？')
    loading.startLoading()
    const revokedMaterial = await salesOrderExecutionApi.revokeMaterial(row.item.id!)
    XEUtils.merge(row.item, revokedMaterial)
    Notifier.messageSuccess('物料撤销成功')
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const addNew = () => {
  addItem({
    category: props.category,
    lossRate: 3,
    colors: [],
    sizes: [],
    status: SalesOrderExecutionStatus.DRAFT.name,
    acquireType: SalesOrderMaterialAcquireType.SELF_PURCHASE.name,
    progress: SalesOrderMaterialProgress.UNPLACED_PURCHASE.name
  } as SalesOrderMaterialDto);
}

const handleConfigColor = (row: EditableItem<SalesOrderMaterialDto>, materialColor: string, garmentColor: string) => {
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

const readConfigColor = (row: EditableItem<SalesOrderMaterialDto>, garmentColor: string) => {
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

const handleConfigSize = (row: EditableItem<SalesOrderMaterialDto>, materialSize: string, garmentSize: string) => {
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

const readConfigSize = (row: EditableItem<SalesOrderMaterialDto>, garmentSize: string) => {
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

const handleConfigConsumption = (row: EditableItem<SalesOrderMaterialDto>, materialConsumption: number, garmentSize: string) => {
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

const readConfigConsumption = (row: EditableItem<SalesOrderMaterialDto>, garmentSize: string) => {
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

const getRowClass = ({row}: { row: EditableItem<SalesOrderMaterialDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>

