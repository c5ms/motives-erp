<template>
  <app-page v-show="!id">
    <app-grid-view :grid="planGrid" pagination query-form-label-width="4em" show-query-form @query="queryPlan">

      <template #form>
        <app-grid-params-field label="计划名称">
          <el-input v-model.trim="planGridQuery.query.name" clearable placeholder="请输入计划名称"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select v-model="planGridQuery.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="planGridQuery.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="planGridQuery.query.status" :dictionary="SysDictionary.BulkPlanStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreatePlan()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryPlan()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="planGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="计划编号" prop="no" width="120" :formatter="appGridFormatter.link(handleOpenPlan)"/>
          <el-table-column label="计划名称" prop="name" min-width="150"/>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.BulkPlanStatus)"/>
          <el-table-column label="预算" prop="budgetStatus" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.BulkPlanBudgetStatus)"/>
          <el-table-column label="物料" prop="materialPlanStatus" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.BulkPlanMaterialStatus)"/>
          <el-table-column label="客户" prop="customer.shortName" width="100"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="客户订单" prop="customerOrderNos" v-slot="{row}">
            <div class="flex flex-wrap gap-1">
              <app-tag v-for="(no) in row.customerOrderNos" :key="no.customerOrderNo">{{ no.customerOrderNo }}</app-tag>
            </div>
          </el-table-column>
          <el-table-column label="颜色" prop="colors" v-slot="{row}">
            <div class="flex  gap-1">
              <app-tag v-for="(color) in row.colors" :key="color.color">{{ color.color }}</app-tag>
            </div>
          </el-table-column>
          <el-table-column label="采购进度" v-slot="{row}" width="100">
            <progress-line :total="row.materialDemandCount || 0" :value="row.materialCompletedCount || 0"/>
          </el-table-column>
          <el-table-column label="备注" prop="remark"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="120">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyPlan(row)"/>
              <el-button :disabled="!BulkPlanService.canDelete(row)" :icon="Delete" @click="deletePlan(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="planCreator" height="500px" title="创建订单计划" width="600px">
    <app-editor-view :editor="planCreator" show-logs @save="savePlan">
      <el-form ref="PlanCreateForm" :model="planCreator.data" label-width="8em" @submit.prevent>
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'计划名称不能为空'}]" class="col-span-2" label="计划名称" prop="name">
            <el-input v-model.trim="planCreator.data.name" clearable maxlength="50" placeholder="请输入名称"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择客户'}]" label="客户" prop="customerId">
            <customer-select v-model="planCreator.data.customerId" :disabled="planCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请输入款号'}]" label="款号" prop="styleNo">
            <el-input v-model.trim="planCreator.data.styleNo" :disabled="planCreator.isEdit" clearable maxlength="50" placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="planCreator.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="planCreator.isLoading" size="default" type="primary" @click="savePlan">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <bulk-plan-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import XEUtils from "xe-utils/ctor";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import bulkPlanApi from '@/application/api/bulkPlanApi.ts';
import type BulkPlanDto from '@/application/model/dto/BulkPlanDto.ts';
import type BulkPlanQuery from '@/application/model/query/BulkPlanQuery.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import BulkPlanEdit from "@/application/view/domain/bulk/BulkPlanEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BulkPlanService from "@/application/service/BulkPlanService.ts";
import BulkPlanStatus from "@/application/model/enums/BulkPlanStatus.ts";
import type BulkMaterialDto from "@/application/model/dto/BulkMaterialDto.ts";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import AppTag from "@/framework/component/AppTag.vue";

const planGrid = useDataGrid<BulkPlanDto>();
const planGridQuery = useDataGridParams<BulkPlanQuery>()
const planCreator = useDataEditor<BulkPlanDto>();

const planCreateForm = useTemplateRef<FormInstance>('PlanCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryPlan = async (reset: boolean = false) => {
  try {
    reset && planGridQuery.reset();
    planGrid.startLoading();
    const result = await bulkPlanApi.query(planGridQuery.query, planGrid.pagination);
    planGrid.updatePage(result)
  } finally {
    planGrid.finishLoading();
  }
};

const deletePlan = async (plan: BulkPlanDto) => {
  await Notifier.messageConfirm('请注意，该操作不可逆,您确定要删除该订单计划么? ')
  try {
    planCreator.startWriting();
    await bulkPlanApi.delete(plan.id!);
    planCreator.addWarning("订单计划已删除");
    planCreator.close();
    await queryPlan();
  } catch (e) {
    planCreator.addError(e as Error);
  } finally {
    planCreator.finishWriting();
  }
};

const handleCreatePlan = async () => {
  planCreator.edit({
    sizes: [], colors: [], customerOrderNos: [], skus: []
  })
};

const savePlan = async () => {
  await get(planCreateForm)?.validate();
  try {
    const saveData = {...planCreator.data} as BulkPlanDto;
    planCreator.startWriting();
    const newPlan = await bulkPlanApi.save(saveData);
    Notifier.messageSuccess("订单计划已保存")
    planCreator.close();
    handleOpenPlan(newPlan);
  } catch (e) {
    planCreator.addError(e as Error);
  } finally {
    planCreator.finishWriting();
  }
};

const handleOpenPlan = (plan: BulkPlanDto) => {
  openById(plan.id)
};

const handleCopyPlan = (plan: BulkPlanDto) => {
  try {
    const copy = XEUtils.clone(plan, true) as BulkPlanDto;
    delete copy.id;
    delete copy.version;
    copy.status = BulkPlanStatus.DRAFT.name;
    copy.createAt = undefined;
    copy.updateAt = undefined;
    copy.materials?.forEach((material: BulkMaterialDto) => {
      delete material.id;
      delete material.version;
    });
    planCreator.edit(copy);
  } catch (e) {
    planCreator.addError(e as Error);
  }
};

onBackToList(() => queryPlan())
</script>
