<template>
  <app-page>
    <app-grid-view :grid="materialTypeGrid" @query="queryMaterialType">
      <template #buttons>
      </template>
      <template #data>
        <el-table :data="materialTypeGrid.rows"
                  :tree-props="{ children: 'children' }"
                  border
                  height="100%"
                  highlight-current-row
                  row-key="id"
                  show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleEditMaterialType)" label="分类名称" min-width="200" prop="name"/>
          <el-table-column label="路径" prop="path" width="200"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" label="物料类型" prop="category" width="130"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialNature)" label="性质" prop="nature" width="130"/>
          <el-table-column label="描述" prop="description" show-overflow-tooltip width="200"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="180">
            <el-button-group>
              <el-button :icon="Plus" @click="handleCreateChild(row)"></el-button>
              <el-button :disabled="!row.id || row.id <= 0" :icon="CopyDocument" @click="handleCopyMaterialType(row)"></el-button>
              <el-button :disabled="!row.id || row.id <= 0" :icon="Delete" @click="deleteMaterialType(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="materialTypeEditor" height="600px" title="物料分类信息" width="800px">
      <app-editor-view :editor="materialTypeEditor" show-logs @save="saveMaterialType(materialTypeEditor.data)">
        <template #buttons>
          <el-button-group>
            <el-button :icon="Check" :loading="materialTypeEditor.isLoading" @click="saveMaterialType(materialTypeEditor.data)">保存</el-button>
            <el-button :disabled="!materialTypeEditor.data.id" :icon="Delete" :loading="materialTypeEditor.isLoading" @click="deleteMaterialType(materialTypeEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="px-1">
            <el-form ref="materialTypeForm" :model="materialTypeEditor.data" label-width="11em" @submit.prevent>
              <el-form-item :rules="[{required: true, message: '物料类型必填'}]" label="物料类型" prop="category">
                <app-dict-select v-model="materialTypeEditor.data.category" :dictionary="SysDictionary.MaterialCategory" :disabled="!!materialTypeEditor.data.id || !!materialTypeEditor.data.parentId || !!materialTypeEditor.data.category" placeholder="请选择物料类型"/>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '分类名称必填'}]" label="分类名称" prop="name">
                <el-input v-model.trim="materialTypeEditor.data.name" clearable maxlength="200"/>
              </el-form-item>
              <el-form-item label="性质" prop="nature">
                <app-dict-select v-model="materialTypeEditor.data.nature" :dictionary="SysDictionary.MaterialNature" placeholder="请选择性质"/>
              </el-form-item>
              <el-form-item label="描述" prop="description">
                <el-input v-model.trim="materialTypeEditor.data.description" :rows="3" maxlength="500" show-word-limit type="textarea"/>
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, useTemplateRef} from "vue";
import {Check, CopyDocument, Delete, Plus} from "@element-plus/icons-vue";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import Notifier from "@/framework/util/Notifier.ts";
import XEUtils from "xe-utils/ctor";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import materialTypeApi from "@/application/api/materialTypeApi.ts";
import type {MaterialTypeDto} from "@/application/model/dto/MaterialTypeDto";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";

const materialTypeForm = useTemplateRef<FormInstance>("materialTypeForm");
const materialTypeEditor = useDataEditor<MaterialTypeDto>();
const materialTypeGrid = useDataGrid<MaterialTypeDto>();

const queryMaterialType = async () => {
  try {
    materialTypeGrid.startLoading();
    const result = await materialTypeApi.listAll();

    const fabricTree = XEUtils.toArrayTree(result.filter(item => item.category === MaterialCategory.FABRIC.name), {
      parentKey: 'parentId',
      key: 'id',
    });
    const accessoryTree = XEUtils.toArrayTree(result.filter(item => item.category === MaterialCategory.ACCESSORY.name), {
      parentKey: 'parentId',
      key: 'id',
    });

    const rootNodes: MaterialTypeDto[] = [
      {
        id: -1,
        name: SysDictionary.MaterialCategory.findLabel(MaterialCategory.FABRIC.name),
        category: MaterialCategory.FABRIC.name,
        children: fabricTree
      } as MaterialTypeDto,
      {
        id: -2,
        name: SysDictionary.MaterialCategory.findLabel(MaterialCategory.ACCESSORY.name),
        category: MaterialCategory.ACCESSORY.name,
        children: accessoryTree
      } as MaterialTypeDto
    ];


    materialTypeGrid.updateRows(rootNodes);
  } finally {
    materialTypeGrid.finishLoading();
  }
};

const deleteMaterialType = async (materialType: MaterialTypeDto) => {
  if (!materialType?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要删除该物料分类吗？");
  try {
    materialTypeEditor.startWriting();
    await materialTypeApi.delete(materialType.id);
    await queryMaterialType();
    materialTypeEditor.addWarning("物料分类已删除");
    materialTypeEditor.close();
  } catch (e) {
    materialTypeEditor.addError(e as Error);
  } finally {
    materialTypeEditor.finishWriting();
  }
};

const handleEditMaterialType = (materialType: MaterialTypeDto) => {
  if (materialType.id && materialType.id < 0) {
    return;
  }
  try {
    materialTypeEditor.edit(materialType);
  } catch (e) {
    materialTypeEditor.addError(e as Error);
  }
};

const handleCreateChild = (parent: MaterialTypeDto) => {
  if (parent.id && parent.id < 0) {
    materialTypeEditor.edit({
      parentId: undefined,
      category: parent.category,
      nature: parent.nature
    });
  } else {
    materialTypeEditor.edit({
      parentId: parent.id,
      category: parent.category,
      nature: parent.nature
    });
  }
};

const handleCopyMaterialType = (materialType: MaterialTypeDto) => {
  try {
    const copy = XEUtils.clone(materialType, true) as MaterialTypeDto;
    delete copy.id;
    materialTypeEditor.edit(copy);
  } catch (e) {
    materialTypeEditor.addError(e as Error);
  }
};

const saveMaterialType = async (materialType: MaterialTypeDto) => {
  await materialTypeForm.value?.validate();
  try {
    materialTypeEditor.startWriting();
    const response = await materialTypeApi.save(materialType);
    materialTypeEditor.merge(response);
    materialTypeEditor.addSuccess("物料分类已保存");
    await queryMaterialType();
  } catch (e) {
    materialTypeEditor.addError(e as Error);
  } finally {
    materialTypeEditor.finishWriting();
  }
};

onMounted(queryMaterialType);
</script>
