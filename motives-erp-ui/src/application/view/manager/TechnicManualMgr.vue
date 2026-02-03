<template>
  <app-page v-show="!id">
    <app-grid-view :grid="technicManualGrid" pagination query-form-label-width="5em" show-query-form @query="queryTechnicManual">

      <template #form>
        <app-grid-params-field label="编号">
          <el-input v-model="technicManualGridParams.query.no" clearable placeholder="请输入编号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="technicManualGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model="technicManualGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="technicManualGridParams.query.status" :dictionary="SysDictionary.TechnicManualStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateTechnicManual">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryTechnicManual()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryTechnicManual(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="technicManualGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="编号" prop="no" width="120" :formatter="appGridFormatter.link(handleOpenTechnicManual)"/>
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.TechnicManualStatus)"/>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="备注" prop="remark" min-width="200"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" align="center" fixed="right" width="120" v-slot="{row}">
            <el-button-group>
              <el-button :disabled="!TechnicManualService.canDelete(row)" :icon="Delete" @click="deleteTechnicManual(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="technicManualCreator" height="600px" title="创建工艺书" width="1000px">
    <app-editor-view :editor="technicManualCreator" show-logs @save="saveTechnicManual">
      <el-form ref="technicManualCreateForm" :model="technicManualCreator.data" label-width="10em" @submit.prevent>
        <div class="grid grid-cols-2 p-8 pr-12">
          <el-form-item :rules="[{required: true, message: '客户必填'}]" label="客户名称" prop="customerId">
            <customer-select-v2 v-model="technicManualCreator.data.customerId"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '款号必填'}]" label="款号" prop="styleNo">
            <el-input v-model.trim="technicManualCreator.data.styleNo" clearable maxlength="50" placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="technicManualCreator.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="technicManualCreator.isLoading" size="default" type="primary" @click="saveTechnicManual">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <technic-manual-edit v-if="id" :id="id!" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {onMounted, useTemplateRef} from "vue";
import {Add, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import technicManualApi from "@/application/api/technicManualApi.ts";
import type TechnicManualDto from "@/application/model/dto/TechnicManualDto.ts";
import type TechnicManualQuery from "@/application/model/query/TechnicManualQuery.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import TechnicManualService from "@/application/service/TechnicManualService.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import TechnicManualEdit from "@/application/view/domain/technic/TechnicManualEdit.vue";
import {get} from "@vueuse/core";
import TechnicManualStatus from "@/application/model/enums/TechnicManualStatus.ts";
import {SystemFormats} from "@/application/common/const.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const technicManualCreateForm = useTemplateRef<FormInstance>("technicManualCreateForm");
const technicManualCreator = useDataEditor<TechnicManualDto>();
const technicManualGrid = useDataGrid<TechnicManualDto>();
const technicManualGridParams = useDataGridParams<TechnicManualQuery>({});
const {id, backToList, openById, onBackToList} = useOpenById()

const queryTechnicManual = async (reset: boolean = false) => {
  try {
    reset && technicManualGridParams.reset();
    technicManualGrid.startLoading();
    const result = await technicManualApi.query(technicManualGridParams.query, technicManualGrid.pagination);
    technicManualGrid.updatePage(result);
  } finally {
    technicManualGrid.finishLoading();
  }
};

const deleteTechnicManual = async (technicManual: TechnicManualDto) => {
  if (!technicManual?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要删除该工艺书吗？");
  try {
    technicManualCreator.startWriting();
    await technicManualApi.delete(technicManual.id);
    technicManualCreator.addWarning("工艺书已删除");
    technicManualCreator.close();
    await queryTechnicManual();
  } catch (e) {
    technicManualCreator.addError(e as Error);
  } finally {
    technicManualCreator.finishWriting();
  }
};

const handleCreateTechnicManual = () => {
  technicManualCreator.edit({
    status: TechnicManualStatus.DRAFT.name,
    attachments: []
  });
};

const handleOpenTechnicManual = (technicManual: TechnicManualDto) => {
  openById(technicManual.id)
};

const saveTechnicManual = async () => {
  await get(technicManualCreateForm)?.validate();
  try {
    const saveData = {...technicManualCreator.data} as TechnicManualDto;
    technicManualCreator.startWriting();
    const newTechnicManual = await technicManualApi.save(saveData);
    Notifier.messageSuccess("工艺书已创建")
    technicManualCreator.close();
    handleOpenTechnicManual(newTechnicManual);
  } catch (e) {
    technicManualCreator.addError(e as Error);
  } finally {
    technicManualCreator.finishWriting();
  }
};

onBackToList(() => queryTechnicManual())
onMounted(queryTechnicManual);
</script>
