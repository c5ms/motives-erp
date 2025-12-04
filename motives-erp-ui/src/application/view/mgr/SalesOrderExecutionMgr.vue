<template>
  <app-page v-show="!id">
    <app-grid-view :grid="executionGrid" @query="queryExecution" query-form-label-width="4em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="计划名称">
          <el-input v-model.trim="executionGridQuery.query.name" clearable placeholder="请输入计划名称"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select v-model="executionGridQuery.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="executionGridQuery.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="executionGridQuery.query.status" :dictionary="SysDictionary.SalesOrderExecutionStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateExecution()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryExecution()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryExecution(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="executionGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="计划编号" prop="no" width="120" :formatter="appGridFormatter.link(handleOpenExecution)"/>
          <el-table-column label="计划名称" prop="name" min-width="150"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderExecutionStatus)"/>
          <el-table-column label="预算" prop="budgetStatus" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderExecutionBudgetStatus)"/>
          <el-table-column label="客户" prop="customer.name" width="100"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="颜色" prop="colors" width="150" :formatter="appGridFormatter.array()"/>
          <el-table-column label="尺码" prop="sizes" width="150" :formatter="appGridFormatter.array()"/>
          <!--          <el-table-column label="面料数" prop="fabrics.length" width="80" align="right" :formatter="appGridFormatter.number()"/>-->
          <!--          <el-table-column label="辅料数" prop="accessories.length" width="80" align="right" :formatter="appGridFormatter.number()"/>-->
          <el-table-column label="采购进度" width="100" v-slot="{row}">
            <progress-line :value="row.materialCompletedCount || 0" :total="row.materialDemandCount || 0"/>
          </el-table-column>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="备注" prop="remark" min-width="200"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyExecution(row)"/>
              <el-button :icon="Delete" @click="deleteExecution(row)" :disabled="!salesOrderExecutionUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window width="600px" height="500px" :editor="executionCreator" title="创建订单执行计划">
    <app-editor-view :editor="executionCreator" @save="saveExecution" show-logs>
      <el-form ref="ExecutionCreateForm" :model="executionCreator.data" @submit.prevent label-width="8em">
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item label="计划名称" prop="name" class="col-span-2" :rules="[{required:true,message:'计划名称不能为空'}]">
            <el-input v-model.trim="executionCreator.data.name" maxlength="50" clearable placeholder="请输入名称"/>
          </el-form-item>
          <el-form-item label="客户" prop="customerId" :rules="[{required:true,message:'请选择客户'}]">
            <customer-select v-model="executionCreator.data.customerId" :disabled="executionCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item label="款号" prop="styleNo" :rules="[{required:true,message:'请输入款号'}]">
            <el-input v-model.trim="executionCreator.data.styleNo" :disabled="executionCreator.isEdit" maxlength="50" clearable placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item label="备注" prop="remark" class="col-span-2">
            <el-input v-model.trim="executionCreator.data.remark" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注信息"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button type="primary" size="default" :loading="executionCreator.isLoading" @click="saveExecution" :icon="Save">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <app-page v-if="!!id" use-scroll animated>
    <sales-order-execution-edit :id="id" @deleted="backToList"/>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import XEUtils from "xe-utils/ctor";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import salesOrderExecutionApi from '@/application/api/salesOrderExecutionApi.ts';
import type {SalesOrderExecutionDto} from '@/application/model/dto/SalesOrderExecutionDto';
import type {SalesOrderExecutionQuery} from '@/application/model/query/SalesOrderExecutionQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import SalesOrderExecutionEdit from "@/application/view/component/order-execution/SalesOrderExecutionEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import salesOrderExecutionUtils from "@/application/service/SalesOrderExecutionService.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SalesOrderExecutionStatus from "@/application/model/enums/SalesOrderExecutionStatus.ts";
import type {SalesOrderMaterialDto} from "@/application/model/dto/SalesOrderMaterialDto.ts";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";

const executionGrid = useDataGrid<SalesOrderExecutionDto>();
const executionGridQuery = useDataGridParams<SalesOrderExecutionQuery>()
const executionCreator = useDataEditor<SalesOrderExecutionDto>();

const executionCreateForm = useTemplateRef<FormInstance>('ExecutionCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryExecution = async (reset: boolean = false) => {
  try {
    reset && executionGridQuery.reset();
    executionGrid.startLoading();
    const result = await salesOrderExecutionApi.query(executionGridQuery.query, executionGrid.pagination);
    executionGrid.updatePage(result)
  } finally {
    executionGrid.finishLoading();
  }
};

const deleteExecution = async (execution: SalesOrderExecutionDto) => {
  await Notifier.messageConfirm('请注意，该操作不可逆,您确定要删除该订单执行计划么? ')
  try {
    executionCreator.startWriting();
    await salesOrderExecutionApi.delete(execution.id!);
    executionCreator.addWarning("订单执行计划已删除");
    executionCreator.close();
    await queryExecution();
  } catch (e) {
    executionCreator.addError(e as Error);
  } finally {
    executionCreator.finishWriting();
  }
};

const handleCreateExecution = async () => {
  executionCreator.edit({})
};

const saveExecution = async () => {
  await get(executionCreateForm)?.validate();
  try {
    const saveData = {...executionCreator.data} as SalesOrderExecutionDto;
    executionCreator.startWriting();
    const newExecution = await salesOrderExecutionApi.save(saveData);
    Notifier.messageSuccess("订单执行计划已保存")
    executionCreator.close();
    handleOpenExecution(newExecution);
  } catch (e) {
    executionCreator.addError(e as Error);
  } finally {
    executionCreator.finishWriting();
  }
};

const handleOpenExecution = (execution: SalesOrderExecutionDto) => {
  openById(execution.id)
};

const handleCopyExecution = (execution: SalesOrderExecutionDto) => {
  try {
    const copy = XEUtils.clone(execution, true) as SalesOrderExecutionDto;
    delete copy.id;
    delete copy.version;
    copy.status = SalesOrderExecutionStatus.DRAFT.name;
    copy.createAt = undefined;
    copy.updateAt = undefined;
    copy.fabrics?.forEach((fabric: SalesOrderMaterialDto) => {
      delete fabric.id;
      delete fabric.version;
    });
    copy.accessories?.forEach((accessory: SalesOrderMaterialDto) => {
      delete accessory.id;
      delete accessory.version;
    });
    executionCreator.edit(copy);
  } catch (e) {
    executionCreator.addError(e as Error);
  }
};

onBackToList(() => queryExecution())
</script>

