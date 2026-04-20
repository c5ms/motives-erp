<template>
  <app-grid-view v-show="!id" :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
    <template #form>
      <app-grid-param label="领用单号">
        <el-input v-model="gridParams.query.no" clearable placeholder="包含" />
      </app-grid-param>
      <app-grid-param label="客户">
        <customer-select-v2 v-model="gridParams.query.customerId" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="款式">
        <style-select-v2 v-model="gridParams.query.styleId" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="状态">
        <app-dict-select v-model="gridParams.query.status" :dictionary="SysDictionary.SampleUsageStatus" clearable placeholder="全部" />
      </app-grid-param>
    </template>
    <template #title>
      <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
    </template>
    <template #buttons>
      <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
      <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
    </template>
    <template #data>
      <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleOpen">
        <el-table-column label="领用单号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpen)" />
        <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.SampleUsageStatus)" />
        <el-table-column label="客户" prop="customer.shortName" width="120" :formatter="appGridFormatter.onEmpty('-')" />
        <el-table-column label="款式" prop="style.styleName" width="150" :formatter="appGridFormatter.onEmpty('-')" />
        <el-table-column label="数量" prop="quantity" align="right" width="80" :formatter="appGridFormatter.number(0)" />
        <el-table-column label="用途" prop="purpose" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.SampleUsagePurpose)" />
        <el-table-column label="领用日期" prop="issueDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
        <el-table-column label="备注" prop="remark" min-width="120" :formatter="appGridFormatter.onEmpty('-')" />
        <el-table-column label="操作" align="center" fixed="right" width="100">
          <template #default="{ row }">
            <el-button :disabled="!SampleUsageService.canDelete(row)" :icon="Delete" @click="handleDelete(row)" />
          </template>
        </el-table-column>
      </el-table>
    </template>
  </app-grid-view>

  <app-editor-window :editor="creator" height="480px" title="新建样衣领用单" width="800px">
    <app-editor-view :editor="creator" @save="saveNew">
      <el-form ref="createForm" :model="creator.data" label-width="8em" @submit.prevent>
        <div class="grid grid-cols-2 p-4">
          <el-form-item :rules="[{ required: true, message: '客户必填' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="creator.data.customerId" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '款式必填' }]" label="款式" prop="styleId">
            <style-select-v2 v-model="creator.data.styleId" clearable placeholder="请选择款式" />
          </el-form-item>
          <el-form-item label="用途" prop="purpose">
            <app-dict-select v-model="creator.data.purpose" :dictionary="SysDictionary.SampleUsagePurpose" clearable placeholder="请选择" />
          </el-form-item>
          <el-form-item label="领用日期" prop="issueDate">
            <el-date-picker v-model="creator.data.issueDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" type="date" style="width: 100%" />
          </el-form-item>
          <el-form-item label="数量" prop="quantity">
            <el-input v-model="creator.data.quantity" type="number" />
          </el-form-item>
          <el-form-item class="col-span-2" label="去向" prop="destination">
            <el-input v-model="creator.data.destination" clearable placeholder="请输入去向" />
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model="creator.data.remark" :rows="2" clearable type="textarea" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center pb-4">
        <el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="saveNew">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <sample-usage-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Check, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import sampleUsageApi from '@/application/api/sampleUsageApi.ts';
import type { SampleUsageDto } from '@/application/model/dto/SampleUsageDto';
import type { SampleUsageQuery } from '@/application/model/query/SampleUsageQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import SampleUsageService from '@/application/service/SampleUsageService.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import SampleUsageEdit from '@/application/view/domain/develop/SampleUsageEdit.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import { SystemConsts } from '@/application/common/SystemConsts';
import SampleUsageStatus from '@/application/model/enums/SampleUsageStatus.ts';
import { get } from '@vueuse/core';

const createForm = useTemplateRef<FormInstance>('createForm');
const creator = useDataEditor<SampleUsageDto>();
const grid = useDataGrid<SampleUsageDto>();
const gridParams = useDataGridParams<SampleUsageQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();

const query = async (reset = false) => {
  try {
    reset && gridParams.reset();
    grid.startLoading();
    const result = await sampleUsageApi.query(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  creator.edit({
    status: SampleUsageStatus.DRAFT.name,
    customerId: undefined,
    styleId: undefined,
    quantity: undefined,
  });
};

const handleOpen = (row: SampleUsageDto) => {
  openById(row.id!);
};

const handleDelete = async (row: SampleUsageDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm('确定删除该样衣领用单吗？');
  await sampleUsageApi.delete(row.id);
  Notifier.messageSuccess('已删除');
  query();
};

const saveNew = async () => {
  await get(createForm)?.validate();
  try {
    creator.startWriting();
    const saved = await sampleUsageApi.save(creator.data);
    Notifier.messageSuccess('样衣领用单已创建');
    creator.close();
    handleOpen(saved);
  } catch (e) {
    creator.addError(e as Error);
  } finally {
    creator.finishWriting();
  }
};

onBackToList(() => query());
onMounted(query);
</script>
