<template>
  <app-page>
    <app-grid-view :grid="clauseGrid" pagination query-form-label-width="5em" show-query-form @query="queryClause">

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
        <el-button :icon="Add" type="primary" @click="handleCreateClause()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryClause()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryClause(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="clauseGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleEditClause)" label="名称" prop="name"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.ClauseType)" align="center" label="类型" prop="type" width="120"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.ClauseStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="130">
            <el-button-group>
              <el-button v-if="ClauseService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)"></el-button>
              <el-button v-if="ClauseService.canEnable(row)" :icon="CheckOne" @click="handleEnable(row)"></el-button>
              <el-button v-if="ClauseService.canDisable(row)" :icon="CloseOne" @click="handleDisable(row)"></el-button>
              <el-button :icon="Copy" @click="handleCopyClause(row)"></el-button>
              <el-button :disabled="!ClauseService.canDelete(row)" :icon="Delete" @click="deleteClause(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="clauseEditor" height="800px" title="条款" width="1000px">
      <app-editor-view :editor="clauseEditor" show-logs @save="saveClause">

        <template #buttons>
          <el-button-group>
            <el-button :disabled="!ClauseService.canEdit(clauseEditor.data)" :icon="Save" :loading="clauseEditor.isLoading" @click="saveClause">保存</el-button>
            <el-button :disabled="!ClauseService.canSubmit(clauseEditor.data)" :icon="Check" :loading="clauseEditor.isLoading" @click="handleSubmit(clauseEditor.data)">提交</el-button>
            <el-button :disabled="!ClauseService.canEnable(clauseEditor.data)" :icon="CheckOne" :loading="clauseEditor.isLoading" @click="handleEnable(clauseEditor.data)">启用</el-button>
            <el-button :disabled="!ClauseService.canDisable(clauseEditor.data)" :icon="CloseOne" :loading="clauseEditor.isLoading" @click="handleDisable(clauseEditor.data)">禁用</el-button>
            <el-button :disabled="!ClauseService.canDelete(clauseEditor.data)" :icon="Delete" :loading="clauseEditor.isLoading" @click="deleteClause(clauseEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-2">
            <el-form ref="clauseForm" :model="clauseEditor.data" class="pr-4" label-width="5em" @submit.prevent>
              <div class="flex flex-row">
                <el-form-item :rules="[{required:true,message:'名称必填'}]" class="flex-1" label="名称" prop="name">
                  <el-input v-model.trim="clauseEditor.data.name" clearable maxlength="200"/>
                </el-form-item>
                <el-form-item :rules="[{required:true,message:'类型必填'}]" class="flex-1" label="类型" prop="type">
                  <app-dict-select v-model="clauseEditor.data.type" :dictionary="SysDictionary.ClauseType" placeholder="请选择类型"/>
                </el-form-item>
              </div>
              <el-form-item :rules="[{required:true,message:'内容必填'}]" label="内容" prop="content">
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

<script lang="ts" setup>
import {onMounted, useTemplateRef} from "vue";
import {Add, Check, CheckOne, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import clauseApi from '@/application/api/clauseApi.ts';
import type ClauseDto from '@/application/model/dto/ClauseDto';
import type ClauseQuery from '@/application/model/query/ClauseQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import ClauseService from "@/application/service/ClauseService.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import ClauseStatus from "@/application/model/enums/ClauseStatus.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import RichTextEditor from "@/application/view/component/common/RichTextEditor.vue";

const clauseForm = useTemplateRef<FormInstance>('clauseForm')
const clauseEditor = useDataEditor<ClauseDto>();
const clauseGrid = useDataGrid<ClauseDto>();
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

const deleteClause = async (clause: ClauseDto) => {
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
  clauseEditor.edit({status: ClauseStatus.DRAFT.name});
};

const handleEditClause = async (clause: ClauseDto) => {
  try {
    clauseEditor.edit(clause)
  } catch (e) {
    clauseEditor.addError(e as Error);
  }
};

const handleSubmit = async (clause: ClauseDto) => {
  if (!clause?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该条款吗？')
  try {
    clauseEditor.startWriting();
    const resp = await clauseApi.submit(clause.id!);
    if (clauseEditor.isVisible && clauseEditor.data.id === clause.id) {
      clauseEditor.addSuccess("已提交");
      clauseEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已提交");
    }
    await queryClause();
  } catch (e) {
    clauseEditor.addError(e as Error);
  } finally {
    clauseEditor.finishWriting();
  }
};

const handleEnable = async (clause: ClauseDto) => {
  if (!clause?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该条款吗？')
  try {
    clauseEditor.startWriting();
    const resp = await clauseApi.enable(clause.id!);
    if (clauseEditor.isVisible && clauseEditor.data.id === clause.id) {
      clauseEditor.addSuccess("已启用");
      clauseEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已启用");
    }
    await queryClause();
  } finally {
    clauseEditor.finishWriting();
  }
};

const handleDisable = async (clause: ClauseDto) => {
  if (!clause?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要禁用该条款吗？')
  try {
    clauseEditor.startWriting();
    const resp = await clauseApi.disable(clause.id!);
    if (clauseEditor.isVisible && clauseEditor.data.id === clause.id) {
      clauseEditor.addSuccess("已禁用");
      clauseEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已禁用");
    }
    await queryClause();
  } finally {
    clauseEditor.finishWriting();
  }
};

const handleCopyClause = async (clause: ClauseDto) => {
  try {
    clause = XEUtils.clone(clause, true);
    delete clause.id;
    delete clause.status;
    delete clause.name;
    clause.status = ClauseStatus.DRAFT.name;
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

