<template>
  <app-page v-show="!id">
    <app-grid-view :grid="returnSlipGrid" pagination query-form-label-width="5em" show-query-form @query="queryReturnSlip">

      <template #form>
        <app-grid-params-field label="工厂">
          <factory-select v-model="returnSlipGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="核料单编号">
          <el-input v-model.trim="returnSlipGridParams.query.no" clearable placeholder="请输入核料单编号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="returnSlipGridParams.query.status" :dictionary="SysDictionary.FactoryMaterialReturnStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="核料日期">
          <el-date-picker v-model="returnSlipGridParams.query.verifyDateStart" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="开始日期" style="width: 100%"/>
        </app-grid-params-field>
        <app-grid-params-field label="至">
          <el-date-picker v-model="returnSlipGridParams.query.verifyDateEnd" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="结束日期" style="width: 100%"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateReturnSlip()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryReturnSlip()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryReturnSlip(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="returnSlipGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleOpenReturnSlip)" label="核料单编号" prop="no" width="140"/>
          <el-table-column label="工厂" prop="factory.shortName" width="150"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="核料日期" prop="verifyDate" width="100"/>
          <el-table-column label="核料人" prop="verifier" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.FactoryMaterialReturnStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column label="备注" prop="remark" min-width="200"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="创建时间" prop="createAt" width="160"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="更新时间" prop="updateAt" width="160"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="100">
            <el-button-group>
              <el-button :disabled="!canDelete(row)" :icon="Delete" type="danger" @click="handleDeleteReturnSlip(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="returnSlipCreator" height="500px" title="创建工厂核料单" width="600px">
    <app-editor-view :editor="returnSlipCreator" show-logs @save="saveReturnSlip">
      <el-form ref="ReturnSlipCreateForm" :model="returnSlipCreator.data" label-width="8em" @submit.prevent>
        <div class=" p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'工厂必填'}]" label="工厂" prop="factoryId">
            <factory-select v-model="returnSlipCreator.data.factoryId" :disabled="returnSlipCreator.isEdit" placeholder="请选择工厂"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'核料日期必填'}]" label="核料日期" prop="verifyDate">
            <el-date-picker v-model="returnSlipCreator.data.verifyDate" :disabled="returnSlipCreator.isEdit" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" style="width: 100%" placeholder="请选择核料日期"/>
          </el-form-item>
          <el-form-item label="核料人" prop="verifier">
            <el-input v-model.trim="returnSlipCreator.data.verifier" :disabled="returnSlipCreator.isEdit" maxlength="100" clearable placeholder="请输入核料人"/>
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model.trim="returnSlipCreator.data.remark" :disabled="returnSlipCreator.isEdit" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="returnSlipCreator.isLoading" size="default" type="primary" @click="saveReturnSlip">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

    <factory-material-return-edit v-if="!!id"  :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import factoryMaterialReturnApi from '@/application/api/factoryMaterialReturnApi.ts';
import type FactoryMaterialReturnDto from '@/application/model/dto/FactoryMaterialReturnDto';
import type {FactoryMaterialReturnQuery} from '@/application/model/query/FactoryMaterialReturnQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import FactoryMaterialReturnEdit from "@/application/view/domain/production/FactoryMaterialReturnEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import {SystemFormats} from "@/application/common/const.ts";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import FactoryMaterialReturnService from "@/application/service/FactoryMaterialReturnService.ts";

const returnSlipGrid = useDataGrid<FactoryMaterialReturnDto>();
const returnSlipGridParams = useDataGridParams<FactoryMaterialReturnQuery>({})
const returnSlipCreator = useDataEditor<FactoryMaterialReturnDto>();

const returnSlipCreateForm = useTemplateRef<FormInstance>('ReturnSlipCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryReturnSlip = async (reset: boolean = false) => {
  try {
    reset && returnSlipGridParams.reset();
    returnSlipGrid.startLoading();
    const result = await factoryMaterialReturnApi.query(returnSlipGridParams.query, returnSlipGrid.pagination);
    returnSlipGrid.updatePage(result)
  } finally {
    returnSlipGrid.finishLoading();
  }
};

const canDelete = (returnSlip: FactoryMaterialReturnDto) => {
  return !!returnSlip?.id && FactoryMaterialReturnService.canDelete(returnSlip);
};

const handleDeleteReturnSlip = async (returnSlip: FactoryMaterialReturnDto) => {
  if (!canDelete(returnSlip)) {
    Notifier.messageWarning('无法删除该核料单');
    return;
  }
  await Notifier.messageConfirm('请注意，该操作不可逆，确认删除该工厂核料单吗？');
  try {
    returnSlipGrid.startLoading();
    await factoryMaterialReturnApi.delete(returnSlip.id!);
    Notifier.messageSuccess('工厂核料单已删除');
    await queryReturnSlip();
  } finally {
    returnSlipGrid.finishLoading();
  }
};

const handleCreateReturnSlip = async () => {
  returnSlipCreator.edit({});
};

const saveReturnSlip = async () => {
  await get(returnSlipCreateForm)?.validate();
  try {
    const saveData = {...returnSlipCreator.data} as FactoryMaterialReturnDto;
    returnSlipCreator.startWriting();
    const newReturnSlip = await factoryMaterialReturnApi.save(saveData);
    Notifier.messageSuccess("工厂核料单已保存")
    returnSlipCreator.close();
    handleOpenReturnSlip(newReturnSlip);
  } catch (e) {
    returnSlipCreator.addError(e as Error);
  } finally {
    returnSlipCreator.finishWriting();
  }
};

const handleOpenReturnSlip = (returnSlip: FactoryMaterialReturnDto) => {
  openById(returnSlip.id)
};

onBackToList(() => queryReturnSlip())
</script>
