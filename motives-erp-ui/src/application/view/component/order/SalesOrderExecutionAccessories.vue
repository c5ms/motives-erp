<template>
  <app-panel>
     <template #buttons  >
       <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="editor.isAnyEditing">保存</el-button>
       <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="editor.startEditAll()" v-if="!editor.isAnyEditing">编辑</el-button>
       <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="editor.isAnyEditing">取消</el-button>
       <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addNew()">添加</el-button>
     </template>
    <el-table :data="editor.editableItems" border empty-text="暂无辅料项目" :row-class-name="getRowClass" @row-dblclick="(row:EditableItem<SalesOrderMaterial>)=>editor.startEdit(row)" native-scrollbar>
      <el-table-column label="ID" width="60" prop="item.id" :formatter="appGridFormatter.onEmpty('未保存')" fixed="left"/>
      <el-table-column label="部位" prop="item.part" width="100" v-slot="{row}" fixed="left">
        <input class="app-table-input" v-model="row.item.part" v-if="row.isEditing" @change="editor.markChanged(row)"/>
        <span v-else>{{ row.item.part || '-' }}</span>
      </el-table-column>
      <el-table-column label="二级分类" prop="item.subcategory" width="120" v-slot="{row}" fixed="left">
        <input class="app-table-input" v-model="row.item.subcategory" v-if="row.isEditing" @change="editor.markChanged(row)"/>
        <span v-else>{{ row.item.subcategory || '-' }}</span>
      </el-table-column>
      <el-table-column label="物料" prop="item.materialId" width="200" v-slot="{row}" fixed="left">
        <material-select v-if="row.isEditing" v-model="row.item.materialId" :category="MaterialCategory.ACCESSORY" @change="editor.markChanged(row)"/>
        <span v-else>{{ getMaterialName(row.item.materialId) || row.item.materialId || '-' }}</span>
      </el-table-column>
      <el-table-column label="规格说明" prop="item.specification" width="150" v-slot="{row}" fixed="left">
        <input class="app-table-input" v-model="row.item.specification" v-if="row.isEditing" @change="editor.markChanged(row)"/>
        <span v-else>{{ row.item.specification || '-' }}</span>
      </el-table-column>
      <el-table-column label="成分" prop="item.composition" width="100" v-slot="{row}">
        <input class="app-table-input" v-model="row.item.composition" v-if="row.isEditing" @change="editor.markChanged(row)"/>
        <span v-else>{{ row.item.composition || '-' }}</span>
      </el-table-column>
      <el-table-column label="幅宽(m)" prop="item.width" width="100" v-slot="{row}">
        <input class="app-table-input" v-model="row.item.width" v-if="row.isEditing" @change="editor.markChanged(row)"/>
        <span v-else>{{ row.item.width || '-' }}</span>
      </el-table-column>
      <el-table-column label="克重" prop="item.gramWeight" width="100" align="right" v-slot="{row}">
        <input type="number" class="app-table-input" v-model="row.item.gramWeight" v-if="row.isEditing" @change="editor.markChanged(row)"/>
        <span v-else>{{ row.item.gramWeight || '-' }}</span>
      </el-table-column>
      <el-table-column label="单位" prop="item.unit" width="80" v-slot="{row}">
        <input class="app-table-input" v-model="row.item.unit" v-if="row.isEditing" @change="editor.markChanged(row)"/>
        <span v-else>{{ row.item.unit || '-' }}</span>
      </el-table-column>
      <el-table-column label="用量" prop="item.consumption" width="100" align="right" v-slot="{row}">
        <input type="number" class="app-table-input" v-model="row.item.consumption" v-if="row.isEditing" @change="editor.markChanged(row)"/>
        <span v-else>{{ row.item.consumption || '-' }}</span>
      </el-table-column>
      <el-table-column label="损耗率" prop="item.lossRate" width="80" align="right" v-slot="{row}" :formatter="appGridFormatter.suffix('%')">
        <input type="number" class="app-table-input" v-model="row.item.lossRate" v-if="row.isEditing" @change="editor.markChanged(row)"/>
        <span v-else>{{ row.item.lossRate || '-' }}</span>
      </el-table-column>
      <el-table-column label="备注" prop="item.remark" min-width="150" v-slot="{row}">
        <input class="app-table-input" v-model="row.item.remark" v-if="row.isEditing" @change="editor.markChanged(row)"/>
        <span v-else>{{ row.item.remark || '-' }}</span>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" v-slot="{row}" fixed="right">
        <app-array-editor-state :item="row"/>
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="editor.startEdit(row)" :disabled="row.isEditing"/>
          <el-button type="warning" :icon="Delete" @click="editor.markDeleted(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {Back, Check, Delete, Edit, Plus} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type {SalesOrderMaterial, SalesOrderExecution} from "@/application/api/salesOrderExecutionApi.ts";
import salesOrderExecutionApi from "@/application/api/salesOrderExecutionApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import {computed, watch} from "vue";
import {MaterialCategory} from "@/application/common/enums.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import MaterialSelect from "@/application/view/component/select/MaterialSelect.vue";
import useMaterialList from "@/application/view/component/select/store/MaterialList.ts";

const props = defineProps<{
  execution: SalesOrderExecution
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])

const materials = computed(() => props.execution.materials || [])
const accessoryMaterials = computed(() => materials.value.filter(m => m.category === MaterialCategory.ACCESSORY))

const editor = useArrayEditor<SalesOrderMaterial>(accessoryMaterials)
const {items: materialItems, load: loadMaterials} = useMaterialList(MaterialCategory.ACCESSORY)

watch(() => props.execution?.materials, () => {
  loadMaterials()
}, {immediate: true})

const getMaterialName = (materialId: string | undefined) => {
  if (!materialId) return null
  const id = typeof materialId === 'string' ? parseInt(materialId) : materialId
  if (isNaN(id)) return null
  const material = materialItems.value.find(m => m.id === id)
  return material?.name
}

watch(accessoryMaterials, (newVal) => {
  if (!editor.isAnyEditing.value && !editor.isAnyChange.value) {
    editor.initial(newVal)
  }
}, {deep: true})

const cancelEdit = async () => {
  if (editor.isAnyChange.value) {
    await Notifier.messageConfirm('您对物料项目有更改未保存，您确认要取消编辑吗？')
  }
  editor.restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()

    const {deleted, changed} = editor.getChangedItems()

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await salesOrderExecutionApi.deleteMaterials(props.execution.id!, ids)
    }

    if (changed.length > 0) {
      const savedMaterials = await salesOrderExecutionApi.saveMaterials(props.execution.id!, changed);
      XEUtils.merge(changed!, savedMaterials)
    }

    emits('saved')
    editor.merge()
    Notifier.messageSuccess("条目已保存")
  } finally {
    loading.finishLoading();
  }
}

const addNew = () => {
  editor.addItem({
    category: MaterialCategory.ACCESSORY,
    lossRate: 3
  } as SalesOrderMaterial);
}

const getRowClass = ({row}: { row: EditableItem<SalesOrderMaterial> }) => {
  return row.isDeleted ?
    'text-gray-300 line-through' :
    ''
}
</script>

