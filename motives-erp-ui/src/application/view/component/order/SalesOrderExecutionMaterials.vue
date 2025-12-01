<template>
  <app-panel :icon="List">
    <template #title>
      <span v-if="isAccessory">辅料清单</span>
      <span v-if="isFabric">面料清单</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addNew()">添加</el-button>
    </template>

    {{ editableItems.map(item => item.item) }}
    <el-table :data="editableItems" border empty-text="暂无面料项目" :row-class-name="getRowClass" @row-dblclick="(row:EditableItem<SalesOrderMaterialDto>)=>startEdit(row)" native-scrollbar key="item.id">
      <el-table-column label="ID" width="60" prop="item.id" :formatter="appGridFormatter.onEmpty('新')"/>
      <el-table-column label="部位" width="60" v-slot="{row}">
        <textarea class="app-table-input" rows="2" v-model="row.item.part" v-if="row.isEditing" @change="markChanged(row)"/>
        <span v-else class="font-bold text-blue-600">{{ row.item.part || '-' }}</span>
      </el-table-column>
      <el-table-column label="物料" width="200" v-slot="{row}" fixed="left">
        <el-descriptions :column="1" border label-width="4em">
          <el-descriptions-item label="物料" label-align="right">
            <material-select v-if="row.isEditing" v-model="row.item.materialId" :category="props.category" @change="mat=>handleMaterialChange( row,mat)"/>
            <span v-else class="font-bold text-blue-600">{{ row.item.material?.name || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="分类" label-align="right">
            <app-dict-render :dictionary="bizDictionary.FabricType" v-if="isFabric && row.item.material" :value="row.item.material!.subcategory" plain/>
            <app-dict-render :dictionary="bizDictionary.AccessoryType" v-if="isAccessory && row.item.material" :value="row.item.material!.subcategory" plain/>
          </el-descriptions-item>
        </el-descriptions>
      </el-table-column>
      <el-table-column label="规格" width="200" v-slot="{row}" fixed="left">
        <div class="flex space-x-1">
          <el-descriptions :column="1" border label-width="4em" class="flex-3">
            <el-descriptions-item label="规格" label-align="right">
              <input class="app-table-input" v-model="row.item.specification" v-if="row.isEditing" @change="markChanged(row)"/>
              <span v-else class="font-bold text-blue-600">{{ row.item.specification || '-' }}</span>
            </el-descriptions-item>

            <el-descriptions-item label="成分" label-align="right">
              <input class="app-table-input" v-model="row.item.composition" v-if="row.isEditing" @change="markChanged(row)"/>
              <span v-else class="font-bold text-blue-600">{{ row.item.composition || '-' }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </el-table-column>
      <el-table-column label="参数" width="200" v-slot="{row}">
        <el-descriptions :column="1" border label-width="4em" class="flex-2">
          <el-descriptions-item label="幅宽" label-align="right">
            <input class="app-table-input" v-model="row.item.width" v-if="row.isEditing" @change="markChanged(row)"/>
            <span v-else class="font-bold text-blue-600">{{ row.item.width || '-' }}</span>
          </el-descriptions-item>

          <el-descriptions-item label="克重" label-align="right">
            <input type="number" class="app-table-input" v-model="row.item.gramWeight" v-if="row.isEditing" @change="markChanged(row)"/>
            <span v-else class="font-bold text-blue-600">{{ row.item.gramWeight || '-' }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </el-table-column>
      <el-table-column label="配置" width="400" v-slot="{row}">
        <div class="flex space-x-1">
          <el-descriptions :column="1" border label-width="4em" class="flex-1">
            <el-descriptions-item label="损耗" label-align="right">
              <div class="flex  items-center space-x-1">
                <input type="number" class="app-table-input" v-model="row.item.lossRate" v-if="row.isEditing" @change="markChanged(row)"/>
                <span v-else class="font-bold text-blue-600">{{ row.item.lossRate || '-' }}</span>
                <span>%</span>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="单耗" label-align="right">
              <div class="flex items-center space-x-1">
                <div v-if="row.isEditing" class="flex justify-center items-center ">
                  <input type="number" class="app-table-input" :disabled="row.item.isConsumptionSeparated" v-model="row.item.consumption" @change="markChanged(row)"/>
                  <app-dict-render :dictionary="bizDictionary.MaterialUnit" v-if="row.item.material" :value="row.item.material.unit" plain/>
                </div>
                <div v-else class="grow">
                  <span class="font-bold text-blue-600">{{ row.item.consumption || '-' }}</span>
                  <app-dict-render :dictionary="bizDictionary.MaterialUnit" v-if="row.item.material" :value="row.item.material.unit" plain/>
                </div>
                <el-checkbox v-model="row.item.isConsumptionSeparated" :disabled="!row.isEditing " @change="markChanged(row)">分量</el-checkbox>
              </div>
            </el-descriptions-item>
          </el-descriptions>

          <el-descriptions :column="1" border label-width="4em" class="flex-1">
            <el-descriptions-item label="颜色" label-align="right">
              <div class="flex  items-center space-x-1">
                <!--                <input class="app-table-input" v-model="row.item.color" :disabled="row.item.isColorSeparated" v-if="row.isEditing" @change="markChanged(row)"/>-->
                <!--                <span v-else class="font-bold text-blue-600 grow">{{ row.item.color || '-' }}</span>-->

                <table-column-input :is-editing="row.isEditing"
                                    :disabled="row.item.isColorSeparated"
                                    v-model="row.item.color"
                                    :display-value="row.item.color"/>

                <el-checkbox v-model="row.item.isColorSeparated" :disabled="!row.isEditing " @change="markChanged(row)">分色</el-checkbox>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="尺码" label-align="right">
              <div class="flex  items-center space-x-1">
                <input class="app-table-input" v-model="row.item.size" :disabled="row.item.isSizeSeparated" v-if="row.isEditing" @change="markChanged(row)"/>
                <span v-else class="font-bold text-blue-600 grow">{{ row.item.size || '-' }}</span>
                <el-checkbox v-model="row.item.isSizeSeparated" :disabled="!row.isEditing" @change="markChanged(row)">分码</el-checkbox>
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </el-table-column>
      <el-table-column label="配色" align="center" label-class-name="bg-blue-100">
        <el-table-column v-for="(color,idx) in props.execution.colors" :label="color" width="80" v-slot="{row}">
          <!--          <input class="app-table-input" v-if="row.isEditing && row.item.isColorSeparated" :value="readConfigColor(row,color)" @input="field=>handleConfigColor(field,row,color)"/>-->
          <!--          <span v-else class="font-bold text-blue-600 grow">{{ readConfigColor(row, color) }}</span>-->

          <table-column-input :is-editing="row.isEditing && row.item.isColorSeparated"
                              @input="(value:string)=>handleConfigColorV2(row,value,color)"
                              :display-value="readConfigColor(row, color)"/>

        </el-table-column>
      </el-table-column>
      <el-table-column label="配码" align="center" label-class-name="bg-blue-100">
        <el-table-column v-for="(size,idx) in props.execution.sizes" :label="size" width="80" v-slot="{row}">
        </el-table-column>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" v-slot="{row}" fixed="right">
        <app-array-editor-state :item="row"/>
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing"/>
          <el-button type="warning" :icon="Delete" @click="markDeleted(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {Back, Check, Delete, Edit, List, Plus} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto";
import type {SalesOrderMaterialDto} from "@/application/model/dto/SalesOrderMaterialDto";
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
import type {MaterialDto} from "@/application/model/dto/MaterialDto";
import {computed} from "vue";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import TableColumnInput from "@/application/view/component/common/TableColumnInput.vue";

const props = defineProps<{
  execution: SalesOrderExecutionDto;
  category: string
}>()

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

const handleMaterialChange = (row: EditableItem<SalesOrderMaterialDto>, mat: MaterialDto) => {
  row.item.material = mat
  markChanged(row)
}

const addNew = () => {
  addItem({
    category: props.category,
    lossRate: 3,
    colors: [],
    sizes: []
  } as SalesOrderMaterialDto);
}

// todo can we extract this to a separate component?
const handleConfigColor = (input: Event, row: EditableItem<SalesOrderMaterialDto>, garmentColor: string) => {
  markChanged(row)
  const materialColor = (input.target as HTMLInputElement)!.value;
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


const handleConfigColorV2 = (row: EditableItem<SalesOrderMaterialDto>, materialColor: string, garmentColor: string) => {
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

const getRowClass = ({row}: { row: EditableItem<SalesOrderMaterialDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>

