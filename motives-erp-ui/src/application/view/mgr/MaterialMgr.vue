<template>
  <app-page class="material-mgr">

    <div class="flex h-full space-x-2">
      <app-panel title="物料分类" :icon="Book" class="w-96">
        <el-tree :data="materialTypes" highlight-current @current-change="handleSelectMaterialType" default-expand-all :expand-on-click-node="false"/>
      </app-panel>

      <div class="grow">
        <el-empty v-if="!selectedType" description="请选择物料类型以管理"/>
        <app-grid-view v-if="selectedType" :grid="materialGrid" @query="queryMaterial" query-form-label-width="5em" pagination show-query-form>
          <template #form>
            <app-grid-params-field label="名称">
              <el-input v-model="materialGridParams.query.name" clearable placeholder="请输入物料名称"/>
            </app-grid-params-field>
            <app-grid-params-field label="状态">
              <app-dict-select v-model="materialGridParams.query.status" :dictionary="SysDictionary.BizDictStatus" clearable placeholder="全部"/>
            </app-grid-params-field>
          </template>

          <template #title>
            <el-button type="primary" :icon="Add" @click="handleCreateMaterial">新建</el-button>
          </template>

          <template #buttons>
            <el-button type="primary" :icon="Search" @click="queryMaterial()">查询</el-button>
            <el-button type="primary" :icon="Undo" @click="queryMaterial(true)">重置</el-button>
          </template>

          <template #data>
            <el-table height="100%" row-key="id" border :data="materialGrid.rows" highlight-current-row show-overflow-tooltip>
              <el-table-column label="面料类型" prop="subcategory"  v-if="selectedType?.category===MaterialCategory.FABRIC.name" width="80" :formatter="appGridFormatter.dict(bizDictionary.FabricType)"/>
              <el-table-column label="辅料类型" prop="subcategory" v-if="selectedType?.category===MaterialCategory.ACCESSORY.name" width="80" :formatter="appGridFormatter.dict(bizDictionary.AccessoryType)"/>
              <el-table-column label="物料名称" prop="name" width="160" :formatter="appGridFormatter.link(handleEditMaterial)"/>
              <el-table-column label="单位" prop="unit" width="100" align="center" :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit)"/>
              <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
              <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.BizDictStatus)"/>
              <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
                <el-button-group>
                  <el-button :icon="Copy" @click="handleCopyMaterial(row)"/>
                  <el-button :icon="Delete" @click="deleteMaterial(row)" :disabled="!materialUtils.canDelete(row)"/>
                </el-button-group>
              </el-table-column>
            </el-table>
          </template>
        </app-grid-view>
      </div>

    </div>


    <app-editor-window width="800px" height="600px" :editor="materialEditor" title="物料信息">
      <app-editor-view :editor="materialEditor" @save="saveMaterial" show-logs>

        <template #buttons>
          <el-button-group>
            <el-button :loading="materialEditor.isLoading" @click="saveMaterial" :icon="Save" :disabled="!materialUtils.canEdit(materialEditor.data)">保存</el-button>
            <el-button :loading="materialEditor.isLoading" @click="handleSubmit(materialEditor.data)" :icon="Check" :disabled="!materialUtils.canSubmit(materialEditor.data)">提交</el-button>
            <el-button :loading="materialEditor.isLoading" @click="handleEnable(materialEditor.data)" :icon="CheckOne" :disabled="!materialUtils.canEnable(materialEditor.data)">启用</el-button>
            <el-button :loading="materialEditor.isLoading" @click="handleDisable(materialEditor.data)" :icon="Close" :disabled="!materialUtils.canDisable(materialEditor.data)">禁用</el-button>
            <el-button :loading="materialEditor.isLoading" @click="deleteMaterial(materialEditor.data)" :icon="Delete" :disabled="!materialUtils.canDelete(materialEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-4">
            <el-form ref="materialForm" :model="materialEditor.data" @submit.prevent label-width="10em" class="px-4">

              <el-form-item label="面料分类" prop="subcategory" :rules="[{required: true, message: '面料分类必须选择'}]" v-if="selectedType?.category===MaterialCategory.FABRIC.name">
                <app-dict-select v-model.trim="materialEditor.data.subcategory" :dictionary="bizDictionary.FabricType"/>
              </el-form-item>

              <el-form-item label="辅料分类" prop="subcategory" :rules="[{required: true, message: '辅料分类必须选择'}]" v-if="selectedType?.category===MaterialCategory.ACCESSORY.name">
                <app-dict-select v-model.trim="materialEditor.data.subcategory" :dictionary="bizDictionary.AccessoryType"/>
              </el-form-item>

              <el-form-item label="物料名称" prop="name">
                <el-input v-model.trim="materialEditor.data.name" maxlength="200" clearable/>
              </el-form-item>

              <el-form-item label="物料单位" prop="unit">
                <app-dict-select v-model="materialEditor.data.unit" :dictionary="bizDictionary.MaterialUnit" placeholder="全部" clearable/>
              </el-form-item>

              <el-form-item label="备注" prop="remark">
                <el-input v-model.trim="materialEditor.data.remark" maxlength="500" type="textarea" :rows="3" show-word-limit/>
              </el-form-item>

            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>


  </app-page>
</template>

<script setup lang="ts">
import {ref, useTemplateRef} from "vue";
import {Add, Book, Check, CheckOne, Close, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {ElTree, FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import materialApi from "@/application/api/materialApi.ts";
import type {MaterialDto} from "@/application/model/dto/MaterialDto";
import type {MaterialQuery} from "@/application/model/query/MaterialQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import XEUtils from "xe-utils/ctor";
import materialUtils from "@/application/service/MaterialService.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import MaterialStatus from "@/application/model/enums/MaterialStatus.ts";

declare interface MaterialTypeNode {
  label: string;
  category: string;
  subcategory: string | null;
  children: MaterialTypeNode[]
}

const materialForm = useTemplateRef<FormInstance>("materialForm");
const materialEditor = useDataEditor<MaterialDto>();
const materialGrid = useDataGrid<MaterialDto>();
const materialGridParams = useDataGridParams<MaterialQuery>({});
const selectedType = ref<MaterialTypeNode>()
const materialTypes = [
  {
    label: bizDictionary.FabricType.schema?.label,
    category: MaterialCategory.FABRIC.name,
    subcategory: null,
    children: bizDictionary.FabricType.entries.map(dictionary => ({
      category: MaterialCategory.FABRIC.name,
      label: dictionary.label,
      subcategory: dictionary.code,
    }))
  },
  {
    label: bizDictionary.AccessoryType.schema?.label,
    category: MaterialCategory.ACCESSORY.name,
    subcategory: null,
    children: bizDictionary.AccessoryType.entries.map(dictionary => ({
      label: dictionary.label,
      category: MaterialCategory.ACCESSORY.name,
      subcategory: dictionary.code,
    }))
  }
] as MaterialTypeNode[]

const handleSelectMaterialType = (node: MaterialTypeNode) => {
  selectedType.value = node;
  queryMaterial();
}

const queryMaterial = async (reset: boolean = false) => {
  if (!selectedType.value) {
    return
  }
  try {
    reset && materialGridParams.reset();
    materialGrid.startLoading();
    const type = selectedType.value as MaterialTypeNode;
    materialGridParams.query.category = type.category;
    materialGridParams.query.subcategory = type.subcategory!;
    const result = await materialApi.query(materialGridParams.query, materialGrid.pagination);
    materialGrid.updatePage(result);
  } finally {
    materialGrid.finishLoading();
  }
};

const deleteMaterial = async (material: MaterialDto) => {
  if (!material?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要删除该物料吗？");
  try {
    materialEditor.startWriting();
    await materialApi.delete(material.id);
    await queryMaterial();
    materialEditor.addWarning("物料已删除");
    if (materialEditor.isVisible && materialEditor.data.id === material.id) {
      materialEditor.close();
    }
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

const handleEditMaterial = (material: MaterialDto) => {
  try {
    materialEditor.edit(material);
  } catch (e) {
    materialEditor.addError(e as Error);
  }
};

const handleCreateMaterial = () => {
  materialEditor.edit({
    status: MaterialStatus.DRAFT.name,
    category: selectedType.value!.category,
    subcategory: selectedType.value!.subcategory!,
  });
};

const handleCopyMaterial = (material: MaterialDto) => {
  try {
    const copy = XEUtils.clone(material, true) as MaterialDto;
    delete copy.id;
    delete copy.status;
    materialEditor.edit(copy);
  } catch (e) {
    materialEditor.addError(e as Error);
  }
};

const handleSubmit = async (material: MaterialDto) => {
  await Notifier.messageConfirm('您确定要提交该物料吗？')
  try {
    materialEditor.startWriting();
    const resp = await materialApi.submit(material.id!);
    materialEditor.addSuccess("已提交");
    materialEditor.merge(resp);
    await queryMaterial();
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

const handleEnable = async (material: MaterialDto) => {
  await Notifier.messageConfirm('您确定要启用该物料吗？')
  try {
    materialEditor.startWriting();
    const resp = await materialApi.enable(material.id!);
    materialEditor.addSuccess("已启用");
    materialEditor.merge(resp);
    await queryMaterial();
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

const handleDisable = async (material: MaterialDto) => {
  await Notifier.messageConfirm('您确定要禁用该物料吗？')
  try {
    materialEditor.startWriting();
    const resp = await materialApi.disable(material.id!);
    materialEditor.addSuccess("已禁用");
    materialEditor.merge(resp);
    await queryMaterial();
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

const saveMaterial = async () => {
  await materialForm.value?.validate();
  try {
    materialEditor.startWriting();
    materialEditor.data.category = selectedType.value!.category;
    const response = await materialApi.save(materialEditor.data);
    materialEditor.merge(response);
    materialEditor.addSuccess("物料已保存");
    await queryMaterial();
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

</script>

