<template>
  <app-page v-show="!id">
    <app-grid-view :grid="budgetGrid" pagination query-form-label-width="4em" show-query-form @query="queryBudget">

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="budgetGridQuery.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="budgetGridQuery.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="budgetGridQuery.query.status" :dictionary="SysDictionary.BulkBudgetStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateBudget()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryBudget()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryBudget(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="budgetGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="预算编号" prop="no" width="120" :formatter="appGridFormatter.link(handleOpenBudget)"/>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.BulkBudgetStatus)"/>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="面料费" prop="fabricFee" align="right" width="100">
            <template #default="{row}">
              {{ row.fabricFee != null ? row.fabricFee.toFixed(2) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="辅料费" prop="accessoryFee" align="right" width="100">
            <template #default="{row}">
              {{ row.accessoryFee != null ? row.accessoryFee.toFixed(2) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="汇率" prop="exchangeRate" align="right" width="100">
            <template #default="{row}">
              {{ row.exchangeRate != null ? row.exchangeRate.toFixed(2) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="税率" prop="taxRate" align="right" width="100">
            <template #default="{row}">
              {{ row.taxRate != null ? row.taxRate.toFixed(2) + '%' : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="120">
            <el-button-group>
              <el-button :disabled="!BulkBudgetService.canDelete(row)" :icon="Delete" @click="deleteBudget(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="budgetCreator" height="500px" title="创建大货预算" width="600px">
    <app-editor-view :editor="budgetCreator" show-logs @save="saveBudget">
      <el-form ref="BudgetCreateForm" :model="budgetCreator.data" label-width="8em" @submit.prevent>
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'请选择客户'}]" label="客户" prop="customerId">
            <customer-select-v2 v-model="budgetCreator.data.customerId" :disabled="budgetCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请输入款号'}]" label="款号" prop="styleNo">
            <el-input v-model.trim="budgetCreator.data.styleNo" :disabled="budgetCreator.isEdit" clearable maxlength="50" placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item label="汇率" prop="exchangeRate">
            <el-input-number v-model="budgetCreator.data.exchangeRate"
                             :precision="8"
                             :step="0.0001"
                             class="w-full"
                             placeholder="请输入汇率"/>
          </el-form-item>
          <el-form-item label="税率" prop="taxRate">
            <el-input-number v-model="budgetCreator.data.taxRate"
                             :precision="8"
                             :step="0.0001"
                             class="w-full"
                             placeholder="请输入税率"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="budgetCreator.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="budgetCreator.isLoading" size="default" type="primary" @click="saveBudget">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <bulk-budget-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import bulkBudgetApi from '@/application/api/bulkBudgetApi.ts';
import type BulkBudgetDto from '@/application/model/dto/BulkBudgetDto.ts';
import type BulkBudgetQuery from '@/application/model/query/BulkBudgetQuery.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import BulkBudgetEdit from "@/application/view/domain/bulk/BulkBudgetEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BulkBudgetService from "@/application/service/BulkBudgetService.ts";
import {SystemFormats} from "@/application/common/const.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const budgetGrid = useDataGrid<BulkBudgetDto>();
const budgetGridQuery = useDataGridParams<BulkBudgetQuery>()
const budgetCreator = useDataEditor<BulkBudgetDto>();

const budgetCreateForm = useTemplateRef<FormInstance>('BudgetCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryBudget = async (reset: boolean = false) => {
  try {
    reset && budgetGridQuery.reset();
    budgetGrid.startLoading();
    const result = await bulkBudgetApi.query(budgetGridQuery.query, budgetGrid.pagination);
    budgetGrid.updatePage(result)
  } finally {
    budgetGrid.finishLoading();
  }
};

const deleteBudget = async (budget: BulkBudgetDto) => {
  await Notifier.messageConfirm('请注意，该操作不可逆,您确定要删除该预算单么? ')
  try {
    budgetCreator.startWriting();
    await bulkBudgetApi.delete(budget.id!);
    budgetCreator.addWarning("预算单已删除");
    budgetCreator.close();
    await queryBudget();
  } catch (e) {
    budgetCreator.addError(e as Error);
  } finally {
    budgetCreator.finishWriting();
  }
};

const handleCreateBudget = async () => {
  budgetCreator.edit({})
};

const saveBudget = async () => {
  await get(budgetCreateForm)?.validate();
  try {
    const saveData = {...budgetCreator.data} as BulkBudgetDto;
    budgetCreator.startWriting();
    const newBudget = await bulkBudgetApi.save(saveData);
    Notifier.messageSuccess("预算单已保存")
    budgetCreator.close();
    handleOpenBudget(newBudget);
  } catch (e) {
    budgetCreator.addError(e as Error);
  } finally {
    budgetCreator.finishWriting();
  }
};

const handleOpenBudget = (budget: BulkBudgetDto) => {
  openById(budget.id)
};

onBackToList(() => queryBudget())
</script>
