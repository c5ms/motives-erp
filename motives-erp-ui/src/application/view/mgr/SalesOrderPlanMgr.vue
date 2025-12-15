<template>
  <app-page v-show="!id">
    <app-grid-view :grid="planGrid" @query="queryPlan" query-form-label-width="4em" pagination show-query-form>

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
          <app-dict-select v-model="planGridQuery.query.status" :dictionary="SysDictionary.SalesOrderPlanStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreatePlan()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryPlan()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="planGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="计划编号" prop="no" width="120" :formatter="appGridFormatter.link(handleOpenPlan)"/>
          <el-table-column label="计划名称" prop="name" min-width="150"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderPlanStatus)"/>
          <el-table-column label="预算计划" prop="budgetStatus" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderPlanBudgetStatus)"/>
          <el-table-column label="物料计划" prop="materialPlanStatus" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderPlanMaterialStatus)"/>
          <el-table-column label="生产计划" prop="productionPlanStatus" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderPlanProductionStatus)"/>
          <el-table-column label="客户" prop="customer.name" width="100"/>
          <el-table-column label="客户订单" prop="customerOrderNos" width="100" :formatter="appGridFormatter.array()"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="颜色" prop="colors" width="150" :formatter="appGridFormatter.array()"/>
          <el-table-column label="尺码" prop="sizes" width="150" :formatter="appGridFormatter.array()"/>
          <el-table-column label="采购进度" width="100" v-slot="{row}">
            <progress-line :value="row.materialCompletedCount || 0" :total="row.materialDemandCount || 0"/>
          </el-table-column>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="备注" prop="remark"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyPlan(row)"/>
              <el-button :icon="Delete" @click="deletePlan(row)" :disabled="!salesOrderPlanUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window width="600px" height="500px" :editor="planCreator" title="创建订单计划">
    <app-editor-view :editor="planCreator" @save="savePlan" show-logs>
      <el-form ref="PlanCreateForm" :model="planCreator.data" @submit.prevent label-width="8em">
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item label="计划名称" prop="name" class="col-span-2" :rules="[{required:true,message:'计划名称不能为空'}]">
            <el-input v-model.trim="planCreator.data.name" maxlength="50" clearable placeholder="请输入名称"/>
          </el-form-item>
          <el-form-item label="客户" prop="customerId" :rules="[{required:true,message:'请选择客户'}]">
            <customer-select v-model="planCreator.data.customerId" :disabled="planCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item label="款号" prop="styleNo" :rules="[{required:true,message:'请输入款号'}]">
            <el-input v-model.trim="planCreator.data.styleNo" :disabled="planCreator.isEdit" maxlength="50" clearable placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item label="备注" prop="remark" class="col-span-2">
            <el-input v-model.trim="planCreator.data.remark" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注信息"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button type="primary" size="default" :loading="planCreator.isLoading" @click="savePlan" :icon="Save">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <app-page v-if="!!id" use-scroll animated>
    <sales-order-plan-edit :id="id" @deleted="backToList"/>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import XEUtils from "xe-utils/ctor";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import salesOrderPlanApi from '@/application/api/salesOrderPlanApi.ts';
import type SalesOrderPlanDto from '@/application/model/dto/SalesOrderPlanDto';
import type SalesOrderPlanQuery from '@/application/model/query/SalesOrderPlanQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import SalesOrderPlanEdit from "@/application/view/component/order-plan/SalesOrderPlanEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import salesOrderPlanUtils from "@/application/service/SalesOrderPlanService.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SalesOrderPlanStatus from "@/application/model/enums/SalesOrderPlanStatus.ts";
import type SalesOrderMaterialDto from "@/application/model/dto/SalesOrderMaterialDto.ts";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";

const planGrid = useDataGrid<SalesOrderPlanDto>();
const planGridQuery = useDataGridParams<SalesOrderPlanQuery>()
const planCreator = useDataEditor<SalesOrderPlanDto>();

const planCreateForm = useTemplateRef<FormInstance>('PlanCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryPlan = async (reset: boolean = false) => {
  try {
    reset && planGridQuery.reset();
    planGrid.startLoading();
    const result = await salesOrderPlanApi.query(planGridQuery.query, planGrid.pagination);
    planGrid.updatePage(result)
  } finally {
    planGrid.finishLoading();
  }
};

const deletePlan = async (plan: SalesOrderPlanDto) => {
  await Notifier.messageConfirm('请注意，该操作不可逆,您确定要删除该订单计划么? ')
  try {
    planCreator.startWriting();
    await salesOrderPlanApi.delete(plan.id!);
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
  planCreator.edit({})
};

const savePlan = async () => {
  await get(planCreateForm)?.validate();
  try {
    const saveData = {...planCreator.data} as SalesOrderPlanDto;
    planCreator.startWriting();
    const newPlan = await salesOrderPlanApi.save(saveData);
    Notifier.messageSuccess("订单计划已保存")
    planCreator.close();
    handleOpenPlan(newPlan);
  } catch (e) {
    planCreator.addError(e as Error);
  } finally {
    planCreator.finishWriting();
  }
};

const handleOpenPlan = (plan: SalesOrderPlanDto) => {
  openById(plan.id)
};

const handleCopyPlan = (plan: SalesOrderPlanDto) => {
  try {
    const copy = XEUtils.clone(plan, true) as SalesOrderPlanDto;
    delete copy.id;
    delete copy.version;
    copy.status = SalesOrderPlanStatus.DRAFT.name;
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
    planCreator.edit(copy);
  } catch (e) {
    planCreator.addError(e as Error);
  }
};

onBackToList(() => queryPlan())
</script>
