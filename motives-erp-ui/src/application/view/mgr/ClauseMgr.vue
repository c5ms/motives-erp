<template>
  <app-page>
    <app-grid-view :grid="clauseGrid" @query="queryClause" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="名称">
          <el-input v-model="clauseGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="类型">
          <app-dict-select v-model="clauseGridParams.query.type" :dictionary="SysDictionary.ClauseType" placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="clauseGridParams.query.status" :dictionary="SysDictionary.ClauseStatus" placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateClause()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryClause()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryClause(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="clauseGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="名称" prop="name" :formatter="appGridFormatter.link(handleEditClause)"/>
          <el-table-column label="类型" prop="type" width="120" align="center" :formatter="appGridFormatter.dict(SysDictionary.ClauseType)"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ClauseStatus)"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyClause(row)"/>
              <el-button :icon="Delete" @click="deleteClause(row)" :disabled="!clauseUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window width="1000px" height="800px" :editor="clauseEditor" title="条款">
      <app-editor-view :editor="clauseEditor" @save="saveClause" show-logs>

        <template #buttons>
          <el-button-group>
            <el-button :loading="clauseEditor.isLoading" @click="saveClause" :icon="Save" :disabled="!clauseUtils.canEdit(clauseEditor.data)">保存</el-button>
            <el-button :loading="clauseEditor.isLoading" @click="handleSubmit(clauseEditor.data)" :icon="Check" :disabled="!clauseUtils.canSubmit(clauseEditor.data)">提交</el-button>
            <el-button :loading="clauseEditor.isLoading" @click="handleEnable(clauseEditor.data)" :icon="CheckOne" :disabled="!clauseUtils.canEnable(clauseEditor.data)">启用</el-button>
            <el-button :loading="clauseEditor.isLoading" @click="handleDisable(clauseEditor.data)" :icon="Close" :disabled="!clauseUtils.canDisable(clauseEditor.data)">禁用</el-button>
            <el-button :loading="clauseEditor.isLoading" @click="deleteClause(clauseEditor.data)" :icon="Delete" :disabled="!clauseUtils.canDelete(clauseEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-2">
            <el-form ref="clauseForm" :model="clauseEditor.data" @submit.prevent label-width="10em" class="px-4">
              <div class="flex flex-row">
                <el-form-item class="flex-1" label="名称" prop="name" :rules="[{required:true,message:'名称必填'}]">
                  <el-input v-model.trim="clauseEditor.data.name" maxlength="200" clearable/>
                </el-form-item>
                <el-form-item class="flex-1" label="类型" prop="type" :rules="[{required:true,message:'类型必填'}]">
                  <app-dict-select v-model="clauseEditor.data.type" :dictionary="SysDictionary.ClauseType" placeholder="请选择类型"/>
                </el-form-item>
              </div>
              <el-form-item label="内容" prop="content" :rules="[{required:true,message:'内容必填'}]">
               <div class="h-170 w-full">
                 <rich-text-editor v-model="clauseEditor.data.content"/>
               </div>
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, useTemplateRef} from "vue";
import {Add, Check, Copy, Delete, Save, Search, Undo, Close, CheckOne} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import clauseApi from '@/application/api/clauseApi.ts';
import type {ClauseDto} from '@/application/model/dto/ClauseDto';
import type {ClauseQuery} from '@/application/model/query/ClauseQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import clauseUtils from "@/application/service/clauseUtils.ts";
import SysDictionary from "@/application/model/SysDictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {Editor, Toolbar} from '@wangeditor-next/editor-for-vue2'
import RichTextEditor from "@/application/view/component/common/RichTextEditor.vue";
import {ClauseStatus} from "@/application/model/enum/ClauseStatus.ts";

const clauseForm = useTemplateRef<FormInstance>('clauseForm')
const clauseEditor = useDataEditor<Clause>();
const clauseGrid = useDataGrid<Clause>();
const clauseGridParams = useDataGridParams<ClauseQuery>({})

const queryClause = async (reset: boolean = false) => {
  try {
    reset && clauseGridParams.reset();
    clauseGrid.startLoading();
    const result = await clauseApi.query(clauseGridParams.query, clauseGrid.pagination);
    clauseGrid.updatePage(result)
  } finally {
    clauseGrid.finishLoading();
  }
};

const deleteClause = async (clause: Clause) => {
  await Notifier.messageConfirm('您确定要删除该条款吗？')
  try {
    clauseEditor.startWriting();
    await clauseApi.delete(clause.id!);
    await queryClause();
    clauseEditor.addWarning("条款已删除");
    clauseEditor.close();
  } catch (e) {
    clauseEditor.addError(e as Error);
  } finally {
    clauseEditor.finishWriting();
  }
};

const handleCreateClause = async () => {
  clauseEditor.edit({status: ClauseStatus.DRAFT});
};

const handleEditClause = async (clause: Clause) => {
  try {
    clauseEditor.edit(clause)
  } catch (e) {
    clauseEditor.addError(e as Error);
  }
};

const handleSubmit = async (clause: Clause) => {
  await Notifier.messageConfirm('您确定要提交该条款吗？')
  try {
    clauseEditor.startWriting();
    const resp = await clauseApi.submit(clause.id!);
    clauseEditor.addSuccess("已提交");
    clauseEditor.merge(resp);
    await queryClause();
  } catch (e) {
    clauseEditor.addError(e as Error);
  } finally {
    clauseEditor.finishWriting();
  }
};

const handleEnable = async (clause: Clause) => {
  await Notifier.messageConfirm('您确定要启用该条款吗？')
  try {
    clauseEditor.startWriting();
    const resp = await clauseApi.enable(clause.id!);
    clauseEditor.addSuccess("已启用");
    clauseEditor.merge(resp);
    await queryClause();
  } catch (e) {
    clauseEditor.addError(e as Error);
  } finally {
    clauseEditor.finishWriting();
  }
};

const handleDisable = async (clause: Clause) => {
  await Notifier.messageConfirm('您确定要禁用该条款吗？')
  try {
    clauseEditor.startWriting();
    const resp = await clauseApi.disable(clause.id!);
    clauseEditor.addSuccess("已禁用");
    clauseEditor.merge(resp);
    await queryClause();
  } catch (e) {
    clauseEditor.addError(e as Error);
  } finally {
    clauseEditor.finishWriting();
  }
};

const handleCopyClause = async (clause: Clause) => {
  try {
    clause = XEUtils.clone(clause, true);
    delete clause.id;
    delete clause.status;
    delete clause.name;
    clause.status = ClauseStatus.DRAFT;
    clauseEditor.edit(clause)
  } catch (e) {
    clauseEditor.addError(e as Error);
  }
};

const saveClause = async () => {
  await clauseForm.value?.validate();
  try {
    clauseEditor.startWriting();
    const response = await clauseApi.save(clauseEditor.data);
    clauseEditor.merge(response);
    clauseEditor.addSuccess("条款已保存");
    await queryClause();
  } catch (e) {
    clauseEditor.addError(e as Error);
  } finally {
    clauseEditor.finishWriting();
  }
};

onMounted(queryClause)
</script>

