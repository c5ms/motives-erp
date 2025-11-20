<template>
  <app-page>
    <div class="flex h-full">
      <div class="w-64 border-r bg-gray-50 flex flex-col">
        <div class="p-2 border-b">
          <el-input
            v-model="treeSearchKeyword"
            placeholder="请输入分类名称"
            clearable
            size="small"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <div class="flex-1 overflow-auto">
          <el-tree
            ref="treeRef"
            :data="treeData"
            :props="treeProps"
            :filter-node-method="filterNode"
            node-key="id"
            :default-expand-all="true"
            highlight-current
            @node-click="handleTreeNodeClick"
            class="p-2"
          >
            <template #default="{ node, data }">
              <span class="flex items-center">
                <span>{{ node.label }}</span>
                <span v-if="data.type === 'material'" class="ml-2 text-xs text-gray-400">({{ data.data?.name }})</span>
              </span>
            </template>
          </el-tree>
        </div>
      </div>

      <div class="flex-1 flex flex-col">
        <app-grid-view
          :grid="materialGrid"
          @query="queryMaterial"
          query-form-label-width="5em"
          pagination
          show-query-form
        >
          <template #form>
            <app-grid-params-field label="类型">
              <app-dict-select v-model="materialGridParams.query.category" :dictionary="dictionary.CategoryType" clearable placeholder="全部"/>
            </app-grid-params-field>
            <app-grid-params-field label="二级分类">
              <el-input v-model="materialGridParams.query.subcategory" clearable placeholder="请输入二级分类"/>
            </app-grid-params-field>
            <app-grid-params-field label="物料名称">
              <el-input v-model="materialGridParams.query.name" clearable placeholder="请输入物料名称"/>
            </app-grid-params-field>
            <app-grid-params-field label="状态">
              <app-dict-select v-model="materialGridParams.query.status" :dictionary="dictionary.BizDictStatus" clearable placeholder="全部"/>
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
            <el-table
              height="100%"
              row-key="id"
              border
              :data="materialGrid.rows"
              highlight-current-row
              show-overflow-tooltip
            >
              <el-table-column label="类型" prop="category" width="100" align="center" :formatter="appGridFormatter.dict(dictionary.CategoryType)"/>
              <el-table-column label="二级分类" prop="subcategory" width="140"/>
              <el-table-column label="物料名称" prop="name" min-width="200" :formatter="appGridFormatter.link(handleEditMaterial)"/>
              <el-table-column label="单位" prop="unit" width="100"/>
              <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(dictionary.BizDictStatus)"/>
              <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
              <el-table-column label="操作" width="240" align="center" fixed="right" v-slot="{row}">
                <el-button-group>
                  <el-button :icon="Switch" @click="handleToggleStatus(row)">{{ row.status === 'ENABLED' ? '停用' : '启用' }}</el-button>
                  <el-button :icon="Copy" @click="handleCopyMaterial(row)"/>          
                  <el-button :icon="Delete" @click="deleteMaterial(row)"/>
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
            <el-button
              :loading="materialEditor.isLoading"
              @click="saveMaterial"
              :icon="Save"
            >
              保存
            </el-button>
            <el-button
              :loading="materialEditor.isLoading"
              @click="deleteMaterial(materialEditor.data)"
              :icon="Delete"
            >
              删除
            </el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-4">
            <el-form
              ref="materialForm"
              :model="materialEditor.data"
              @submit.prevent
              label-width="10em"
              class="px-4"
            >
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item
                    label="类型"
                    prop="category"
                    :rules="[{required: true, message: '类型必填'}]"
                  >
                    <app-dict-select v-model="materialEditor.data.category" :dictionary="dictionary.CategoryType" clearable placeholder="请选择类型"/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item
                    label="二级分类"
                    prop="subcategory"
                    :rules="[{required: true, message: '二级分类必填'}]"
                  >
                    <el-input v-model.trim="materialEditor.data.subcategory" maxlength="100" clearable/>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item label="物料名称" prop="name">
                    <el-input v-model.trim="materialEditor.data.name" maxlength="200" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="单位" prop="unit">
                    <el-input v-model.trim="materialEditor.data.unit" maxlength="50" clearable/>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="备注" prop="remark">
                <el-input v-model.trim="materialEditor.data.remark" maxlength="500" type="textarea" :rows="3" show-word-limit/>
              </el-form-item>

              <el-form-item label="状态" prop="status">
                <app-dict-select v-model="materialEditor.data.status" :dictionary="dictionary.BizDictStatus" clearable placeholder="请选择状态"/>
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, useTemplateRef, ref, watch, computed} from "vue";
import {Add, Copy, Delete, Save, Search, Switch, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import type {ElTree} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import XEUtils from "xe-utils/ctor";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import materialApi, {type MaterialDto as Material, type MaterialQuery, type MaterialCategory, type MaterialSubcategory} from "@/application/api/materialApi.ts";
import dictionary from "@/application/common/dictionary.ts";

const materialForm = useTemplateRef<FormInstance>("materialForm");
const materialEditor = useDataEditor<Material>();
const materialGrid = useDataGrid<Material>();
const materialGridParams = useDataGridParams<MaterialQuery>({});
const treeRef = useTemplateRef<InstanceType<typeof ElTree>>("treeRef");
const treeSearchKeyword = ref("");
const treeData = ref<any[]>([]);
const selectedNode = ref<any>(null);

const treeProps = {
  children: 'children',
  label: 'label',
};

watch(treeSearchKeyword, (val) => {
  treeRef.value?.filter(val);
});

const filterNode = (value: string, data: any) => {
  if (!value) return true;
  return data.label?.includes(value) || data.data?.name?.includes(value);
};

const buildTreeData = (categories: MaterialCategory[]): any[] => {
  return categories.map(category => {
    const categoryNode: any = {
      id: `category_${category.category}`,
      label: category.categoryLabel || category.category,
      type: 'category',
      data: category,
      children: category.children?.map(subcategory => {
        const firstMaterial = subcategory.children?.[0];
        const subcategoryNode: any = {
          id: `subcategory_${category.category}_${subcategory.subcategory}`,
          label: subcategory.subcategory || '',
          type: 'subcategory',
          data: {
            ...subcategory,
            category: category.category,
          },
          children: subcategory.children?.map(material => ({
            id: `material_${material.id}`,
            label: material.name || '',
            type: 'material',
            data: material,
          })) || [],
        };
        return subcategoryNode;
      }) || [],
    };
    return categoryNode;
  });
};

const loadTreeData = async () => {
  try {
    const result = await materialApi.tree();
    treeData.value = buildTreeData(result);
  } catch (e) {
    Notifier.messageError((e as Error).message || "加载树数据失败");
  }
};

const handleTreeNodeClick = (data: any) => {
  selectedNode.value = data;
  if (data.type === 'category') {
    materialGridParams.query.category = data.data.category;
    materialGridParams.query.subcategory = undefined;
    materialGridParams.query.name = undefined;
  } else if (data.type === 'subcategory') {
    materialGridParams.query.category = data.data.category;
    materialGridParams.query.subcategory = data.data.subcategory;
    materialGridParams.query.name = undefined;
  } else if (data.type === 'material') {
    materialGridParams.query.category = data.data.category;
    materialGridParams.query.subcategory = data.data.subcategory;
    materialGridParams.query.name = data.data.name;
  }
  queryMaterial();
};

const queryMaterial = async (reset: boolean = false) => {
  try {
    reset && materialGridParams.reset();
    materialGrid.startLoading();
    const result = await materialApi.query(materialGridParams.query, materialGrid.pagination);
    materialGrid.updatePage(result);
  } finally {
    materialGrid.finishLoading();
  }
};

const deleteMaterial = async (material: Material) => {
  if (!material?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要删除该物料吗？");
  try {
    materialEditor.startWriting();
    await materialApi.delete(material.id);
    await queryMaterial();
    await loadTreeData();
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

const handleCreateMaterial = () => {
  const newMaterial: any = {
    status: "ENABLED",
  };
  if (selectedNode.value?.type === 'category') {
    newMaterial.category = selectedNode.value.data.category;
  } else if (selectedNode.value?.type === 'subcategory') {
    newMaterial.category = selectedNode.value.data.category;
    newMaterial.subcategory = selectedNode.value.data.subcategory;
  } else if (selectedNode.value?.type === 'material') {
    newMaterial.category = selectedNode.value.data.category;
    newMaterial.subcategory = selectedNode.value.data.subcategory;
  }
  materialEditor.edit(newMaterial);
};

const handleEditMaterial = (material: Material) => {
  try {
    materialEditor.edit(material);
  } catch (e) {
    materialEditor.addError(e as Error);
  }
};

const handleCopyMaterial = (material: Material) => {
  try {
    const copy = XEUtils.clone(material, true) as Material;
    delete copy.id;
    delete copy.version;
    copy.status = "ENABLED";
    materialEditor.edit(copy);
  } catch (e) {
    materialEditor.addError(e as Error);
  }
};

const handleToggleStatus = async (material: Material) => {
  if (!material?.id) {
    return;
  }
  const currentStatus = material.status;
  const action = currentStatus === "ENABLED" ? "停用" : "启用";
  await Notifier.messageConfirm(`您确定要${action}该物料吗？`);
  try {
    materialGrid.startLoading();
    await materialApi.toggleStatus(material.id);
    await queryMaterial();
    await loadTreeData();
    Notifier.messageSuccess(`物料已${action}`);
  } catch (e) {
    Notifier.messageError((e as Error).message || `${action}失败`);
  } finally {
    materialGrid.finishLoading();
  }
};

const saveMaterial = async () => {
  await materialForm.value?.validate();
  try {
    materialEditor.startWriting();
    const response = await materialApi.save(materialEditor.data);
    materialEditor.merge(response);
    materialEditor.addSuccess("物料已保存");
    await queryMaterial();
    await loadTreeData();
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

onMounted(() => {
  loadTreeData();
  queryMaterial();
});
</script>

<style scoped>
:deep(.el-tree-node__content) {
  height: 32px;
  line-height: 32px;
}
</style>
