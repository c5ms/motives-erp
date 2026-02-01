<template>
  <app-page>
    <app-grid-view :grid="applyGrid" pagination query-form-label-width="5em" show-query-form @query="queryApply">
      <template #title>
        <div class="flex items-center justify-between w-full">

          <el-button :icon="Add" type="primary" @click="handleCreate">新建</el-button>
        </div>
      </template>
      <template #form>
        <app-grid-params-field label="客户">
          <customer-select v-model="applyGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="applyGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryApply()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryApply(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="applyGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleEdit)" label="单号" prop="no" width="120"/>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column label="物料类型" prop="category" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
          <el-table-column label="开发款号" prop="styleNo" width="120"/>
          <el-table-column label="需求描述" prop="description" min-width="160" show-overflow-tooltip/>
          <el-table-column label="需求交期" prop="requiredDeliveryDate" width="120" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialDevApplyStatus)"/>
          <el-table-column label="物料ID" prop="completedMaterialId" align="center" width="100"/>
          <el-table-column label="物料品号" prop="completedMaterial.internalMaterialNo" min-width="120" show-overflow-tooltip/>
          <el-table-column label="物料供应商" prop="completedMaterial.supplier.shortName" min-width="120" show-overflow-tooltip/>
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="150">
            <el-button-group>
              <el-button :disabled="!MaterialDevApplyService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)">提交</el-button>
              <el-button :disabled="!MaterialDevApplyService.canRevoke(row)" :icon="Undo" @click="handleRevoke(row)">撤销</el-button>
              <el-button :disabled="!MaterialDevApplyService.canDelete(row)" :icon="Delete" @click="deleteApply(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="applyEditor" height="480px" title="物料开发申请" width="640px">
      <app-editor-view :editor="applyEditor" show-logs @save="saveApply">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!MaterialDevApplyService.canEdit(applyEditor.data)" :icon="Save" :loading="applyEditor.isLoading" @click="saveApply">保存</el-button>
            <el-button :disabled="!MaterialDevApplyService.canSubmit(applyEditor.data)" :icon="CheckOne" :loading="applyEditor.isLoading" @click="handleSubmit(applyEditor.data)">提交</el-button>
            <el-button v-if="MaterialDevApplyService.canRevoke(applyEditor.data)" :icon="Undo" :loading="applyEditor.isLoading" @click="handleRevoke(applyEditor.data)">撤销</el-button>
            <el-button :disabled="!MaterialDevApplyService.canDelete(applyEditor.data)" :icon="Delete" :loading="applyEditor.isLoading" @click="deleteApply(applyEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="applyFormRef" :model="applyEditor.data" label-width="8em" @submit.prevent>
              <el-form-item v-if="applyEditor.data.no" label="申请编号" prop="no">
                <el-input v-model="applyEditor.data.no" disabled/>
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '请选择物料类型' }]" label="物料类型" prop="category">
                <app-dict-select v-model="applyEditor.data.category" :disabled="!MaterialDevApplyService.canEdit(applyEditor.data)" :dictionary="SysDictionary.MaterialCategory" placeholder="请选择物料类型"/>
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
                <customer-select v-model="applyEditor.data.customerId" :disabled="!MaterialDevApplyService.canEdit(applyEditor.data)" placeholder="请选择客户"/>
              </el-form-item>
              <el-form-item label="开发款号" prop="styleNo">
                <el-input v-model.trim="applyEditor.data.styleNo" :disabled="!MaterialDevApplyService.canEdit(applyEditor.data)" clearable maxlength="100" placeholder="请输入开发款号"/>
              </el-form-item>
              <el-form-item label="需求交期" prop="requiredDeliveryDate">
                <el-date-picker v-model="applyEditor.data.requiredDeliveryDate"
                                :disabled="!MaterialDevApplyService.canEdit(applyEditor.data)"
                                type="date"
                                value-format="YYYY-MM-DD"
                                placeholder="请选择需求交期"/>
              </el-form-item>
              <el-form-item label="需求描述" prop="description">
                <el-input v-model.trim="applyEditor.data.description" :disabled="!MaterialDevApplyService.canEdit(applyEditor.data)" :rows="3" maxlength="1000" show-word-limit type="textarea" placeholder="请输入需求描述"/>
              </el-form-item>
              <el-form-item label="备注" prop="remark">
                <el-input v-model.trim="applyEditor.data.remark" :disabled="!MaterialDevApplyService.canEdit(applyEditor.data)" :rows="2" maxlength="500" show-word-limit type="textarea" placeholder="请输入备注"/>
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref, useTemplateRef, watch} from "vue";
import {Add, Check, CheckOne, Checklist, Delete, List, Save, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import Notifier from "@/framework/util/Notifier.ts";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import type MaterialDevApplyDto from "@/application/model/dto/MaterialDevApplyDto.ts";
import type MaterialDevApplyQuery from "@/application/model/query/MaterialDevApplyQuery.ts";
import materialDevApplyApi from "@/application/api/materialDevApplyApi.ts";
import MaterialDevApplyService from "@/application/service/MaterialDevApplyService.ts";
import MaterialDevApplyStatus from "@/application/model/enums/MaterialDevApplyStatus.ts";

const applyFormRef = useTemplateRef<FormInstance>("applyFormRef");
const applyEditor = useDataEditor<MaterialDevApplyDto>();
const applyGrid = useDataGrid<MaterialDevApplyDto>();
const applyGridParams = useDataGridParams<MaterialDevApplyQuery>({});

const queryApply = async (reset = false) => {
  try {
    reset && applyGridParams.reset();
    applyGrid.startLoading();
    const result = await materialDevApplyApi.query(applyGridParams.query , applyGrid.pagination);
    applyGrid.updatePage(result);
  } finally {
    applyGrid.finishLoading();
  }
};


const handleCreate = () => {
  applyEditor.edit({status: MaterialDevApplyStatus.DRAFT.name});
};

const handleEdit = async (row: MaterialDevApplyDto) => {
  applyEditor.open();
  try {
    const detail = await materialDevApplyApi.getById(row.id!);
    applyEditor.edit(detail);
  } catch (e) {
    applyEditor.addError(e as Error);
    applyEditor.close();
  }
};

const saveApply = async () => {
  await applyFormRef.value?.validate();
  try {
    applyEditor.startWriting();
    const response = await materialDevApplyApi.save(applyEditor.data);
    applyEditor.merge(response);
    applyEditor.addSuccess("已保存");
    await queryApply();
  } catch (e) {
    applyEditor.addError(e as Error);
  } finally {
    applyEditor.finishWriting();
  }
};

const deleteApply = async (row: MaterialDevApplyDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确定要删除该开发申请吗？");
  try {
    applyEditor.startWriting();
    await materialDevApplyApi.delete(row.id);
    await queryApply();
    applyEditor.addWarning("已删除");
    applyEditor.close();
  } catch (e) {
    applyEditor.addError(e as Error);
  } finally {
    applyEditor.finishWriting();
  }
};

const handleSubmit = async (row: MaterialDevApplyDto) => {
  if (!row?.id) return;
  try {
    await Notifier.messageConfirm("确定要提交该开发申请吗？");
    applyEditor.startWriting();
    const response = await materialDevApplyApi.submit(row.id);
    applyEditor.merge(response);
    applyEditor.addSuccess("已提交，已生成开发需求");
    await queryApply();
  } catch (e) {
    applyEditor.addError(e as Error);
  } finally {
    applyEditor.finishWriting();
  }
};

const handleRevoke = async (row: MaterialDevApplyDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确定要撤销提交吗？撤销后申请回退为草稿，关联开发需求将被删除。");
  try {
    applyEditor.startWriting();
    const response = await materialDevApplyApi.revoke(row.id);
    applyEditor.merge(response);
    applyEditor.addSuccess("已撤销提交，已回退为草稿");
    await queryApply();
  } catch (e) {
    applyEditor.addError(e as Error);
  } finally {
    applyEditor.finishWriting();
  }
};

onMounted(queryApply);
</script>

<style scoped>
@reference "tailwindcss";

.approval-tabs {
  @apply -mb-1;
}

.approval-tabs :deep(.el-tabs__header) {
  @apply mb-0;
}

.approval-tabs :deep(.el-tabs__nav-wrap::after) {
  @apply bg-gray-200;
}

.approval-tabs :deep(.el-tabs__item) {
  @apply px-4 py-2 text-sm font-medium text-gray-600 transition-colors duration-200;
  @apply hover:text-blue-600;
}

.approval-tabs :deep(.el-tabs__item.is-active) {
  @apply text-blue-600 font-semibold;
}

.approval-tabs :deep(.el-tabs__item .flex) {
  @apply items-center;
}

.approval-tabs :deep(.el-tabs__item .flex span) {
  @apply leading-none;
}

.approval-tabs :deep(.el-tabs__active-bar) {
  @apply bg-blue-600;
  height: 2px;
}
</style>
