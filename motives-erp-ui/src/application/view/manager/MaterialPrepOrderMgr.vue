<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="4em" show-query-form @query="queryList">
      <template #form>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="gridQuery.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="gridQuery.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="gridQuery.query.status" :dictionary="SysDictionary.MaterialPreparationStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryList()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryList(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleOpen)" label="单号" prop="no" width="120"/>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column label="款号" prop="styleNo" width="120"/>
          <el-table-column label="物料类型" prop="category" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
          <el-table-column label="备料原因" prop="purpose" align="center" width="120" :formatter="appGridFormatter.dict(SysDictionary.MaterialPreparationPurpose)"/>
          <el-table-column label="季节" prop="season" width="120"/>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialPreparationStatus)"/>
          <el-table-column label="创建时间" prop="createAt" width="160"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="120">
            <el-button-group>
              <el-button :disabled="!MaterialPreparationService.canDelete(row)" :icon="Delete" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="editor" height="400px" title="创建备料单" width="600px">
    <app-editor-view :editor="editor" @save="save">
      <el-form ref="FormRef" :model="editor.data" label-width="6em" @submit.prevent>
        <div class="grid grid-cols-2 gap-4 p-4">
          <el-form-item :rules="[{required:true,message:'请选择客户'}]" label="客户" prop="customerId">
            <customer-select-v2 v-model="editor.data.customerId" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请输入款号'}]" label="款号" prop="styleNo">
            <el-input v-model.trim="editor.data.styleNo" clearable maxlength="50" placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择物料类型'}]" label="物料类型" prop="category">
            <app-dict-select v-model="editor.data.category" :dictionary="SysDictionary.MaterialCategory" placeholder="请选择物料类型"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择备料原因'}]" label="备料原因" prop="purpose">
            <app-dict-select v-model="editor.data.purpose" :dictionary="SysDictionary.MaterialPreparationPurpose" placeholder="请选择备料目的"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="季节" prop="season">
            <el-input v-model.trim="editor.data.season" clearable maxlength="50" placeholder="请输入季节"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="editor.isLoading" size="default" type="primary" @click="save">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <material-preparation-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {ref} from "vue";
import {Add, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import {get} from "@vueuse/core";
import type {FormInstance} from "element-plus";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import type materialPrepOrderDto from "@/application/model/dto/MaterialPrepOrderDto.ts";
import type MaterialPrepOrderQuery from "@/application/model/query/MaterialPrepOrderQuery.ts";
import materialPrepOrderApi from "@/application/api/materialPrepOrderApi.ts";
import MaterialPreparationService from "@/application/service/MaterialPreparationService.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import MaterialPreparationEdit from "@/application/view/domain/material/MaterialPrepOrderEdit.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const grid = useDataGrid<materialPrepOrderDto>();
const gridQuery = useDataGridParams<MaterialPrepOrderQuery>();
const editor = useDataEditor<materialPrepOrderDto>();
const FormRef = ref<FormInstance>();

const {id, backToList, openById, onBackToList} = useOpenById()

const queryList = async (reset: boolean = false) => {
  try {
    reset && gridQuery.reset();
    grid.startLoading();
    const res = await materialPrepOrderApi.query(gridQuery.query, grid.pagination);
    grid.updatePage(res);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  editor.edit({status: "DRAFT"});
};

const handleOpen = (row: materialPrepOrderDto) => {
  openById(row.id)
};

const handleDelete = async (row: materialPrepOrderDto) => {
  await Notifier.messageConfirm("删除后不可恢复，确定删除？");
  await materialPrepOrderApi.delete(row.id!);
  await queryList();
};

const save = async () => {
  await get(FormRef)?.validate();
  editor.startWriting();
  try {
    const saved = await materialPrepOrderApi.save(editor.data);
    Notifier.messageSuccess("已创建");
    editor.close();
    await queryList();
    handleOpen(saved);
  } finally {
    editor.finishWriting();
  }
};

onBackToList(() => queryList())
queryList();
</script>

