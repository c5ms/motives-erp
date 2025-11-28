<template>
  <app-panel>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addNew()">添加</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无面料项目" :row-class-name="getRowClass" @row-dblclick="(row:EditableItem<SalesOrderMaterial>)=>startEdit(row)" native-scrollbar>
      <el-table-column label="ID" width="60" prop="item.id" :formatter="appGridFormatter.onEmpty('新')"/>
      <el-table-column label="部位" prop="item.part" width="100" v-slot="{row}">
        <input class="app-table-input" v-model="row.item.part" v-if="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.part || '-' }}</span>
      </el-table-column>
      <el-table-column label="物料" prop="item.materialId" width="200" v-slot="{row}">
        <material-select v-if="row.isEditing" v-model="row.item.materialId" :category="props.category" @change="mat=>handleMaterialChange( row,mat)"/>
        <span v-else>{{ row.item.material?.name || row.item.materialId || '-' }}</span>
      </el-table-column>
      <el-table-column label="分类" prop="item.subcategory" width="80" v-slot="{row}">
        <app-dict-render :dictionary="bizDictionary.FabricType" v-if="category===MaterialCategory.FABRIC && row.item.material" :value="row.item.material!.subcategory"/>
        <app-dict-render :dictionary="bizDictionary.AccessoryType" v-if="category===MaterialCategory.ACCESSORY && row.item.material" :value="row.item.material!.subcategory"/>
      </el-table-column>
      <el-table-column label="单位" prop="item.unit" width="80" v-slot="{row}" align="center">
        <app-dict-render :dictionary="bizDictionary.MaterialUnit" v-if="row.item.material" :value="row.item.material.unit"/>
      </el-table-column>
      <el-table-column label="规格" prop="item.specification" v-slot="{row}">
        <input class="app-table-input" v-model="row.item.specification" v-if="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.specification || '-' }}</span>
      </el-table-column>
      <el-table-column label="成分" prop="item.composition" width="100" v-slot="{row}">
        <input class="app-table-input" v-model="row.item.composition" v-if="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.composition || '-' }}</span>
      </el-table-column>
      <el-table-column label="幅宽(m)" prop="item.width" width="100" v-slot="{row}">
        <input class="app-table-input" v-model="row.item.width" v-if="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.width || '-' }}</span>
      </el-table-column>
      <el-table-column label="克重" prop="item.gramWeight" width="100" align="right" v-slot="{row}">
        <input type="number" class="app-table-input" v-model="row.item.gramWeight" v-if="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.gramWeight || '-' }}</span>
      </el-table-column>
      <el-table-column label="用量" prop="item.consumption" width="100" align="right" v-slot="{row}">
        <input type="number" class="app-table-input" v-model="row.item.consumption" v-if="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.consumption || '-' }}</span>
      </el-table-column>
      <el-table-column label="损耗率%" prop="item.lossRate" width="80" align="right" v-slot="{row}" :formatter="appGridFormatter.suffix('%')">
        <input type="number" class="app-table-input" v-model="row.item.lossRate" v-if="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.lossRate || '-' }}</span>
      </el-table-column>
      <el-table-column label="备注" prop="item.remark" min-width="100" v-slot="{row}">
        <input class="app-table-input" v-model="row.item.remark" v-if="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.remark || '-' }}</span>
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
import {Back, Check, Delete, Edit, Plus} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type {SalesOrderExecution, SalesOrderMaterial} from "@/application/api/salesOrderExecutionApi.ts";
import salesOrderExecutionApi from "@/application/api/salesOrderExecutionApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import {MaterialCategory} from "@/application/common/enums.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import MaterialSelect from "@/application/view/component/select/MaterialSelect.vue";
import bizDictionary from "@/application/common/BizDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import type {Material} from "@/application/api/materialApi.ts";
import {computed} from "vue";

const props = defineProps<{
  execution: SalesOrderExecution;
  category: MaterialCategory
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const materials = computed(() => {
  return props.category === MaterialCategory.FABRIC
    ? props.execution.fabrics || []
    : props.execution.accessories || []
})

const {
  markChanged,
  markDeleted,
  startEdit,
  startEditAll,
  addItem,
  insertItem,
  getChangedItems,
  merge,
  restore,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<SalesOrderMaterial>(materials)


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

const handleMaterialChange = (row: EditableItem<SalesOrderMaterial>, mat: Material) => {
  row.item.material = mat
  markChanged(row)
}

const addNew = () => {
  addItem({
    category: props.category,
    lossRate: 3
  } as SalesOrderMaterial);
}

const getRowClass = ({row}: { row: EditableItem<SalesOrderMaterial> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>

