<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #form>
        <app-grid-param label="单号">
          <el-input v-model="params.query.no" clearable />
        </app-grid-param>
        <app-grid-param label="保单号">
          <el-input v-model="params.query.policyNo" clearable />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.SinosureStatus" clearable />
        </app-grid-param>
        <app-grid-param label="启运日期">
          <el-date-picker
            v-model="departureDateRange"
            end-placeholder="结束日期"
            range-separator="至"
            start-placeholder="开始日期"
            type="daterange"
            value-format="YYYY-MM-DD"
            single-panel
            @change="handleDepartureDateRangeChange"
          />
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="单号" prop="no" width="150" fixed="left" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SinosureStatus)" />
          <el-table-column label="保单号" prop="policyNo" width="180" />
          <el-table-column label="启运日期从" prop="departureDateFrom" width="110" align="center" />
          <el-table-column label="启运日期至" prop="departureDateTo" width="110" align="center" />
          <el-table-column label="创建人" prop="creator" width="120" />
          <el-table-column label="创建部门" prop="createDeptName" width="150" />
          <el-table-column label="创建时间" prop="createAt" width="160" align="center" />
          <el-table-column label="更新时间" prop="updateAt" width="160" align="center" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="120">
            <el-button-group>
              <el-button v-if="row.status === 'DRAFT'" :disabled="!SinosureService.canEffective(row)" :icon="CircleCheck" title="生效" type="success" @click="handleEffective(row)"></el-button>
              <el-button v-if="row.status === 'EFFECTIVE'" :disabled="!SinosureService.canRevoke(row)" :icon="RefreshLeft" title="撤销" type="warning" @click="handleRevoke(row)"></el-button>
              <el-button v-if="row.status === 'DRAFT'" :disabled="!SinosureService.canDelete(row)" :icon="Delete" title="删除" type="danger" @click="handleDelete(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="新建出口险单据" width="800px" height="500px" @close="creator.close()">
      <app-editor-view :editor="creator" show-logs @save="save">
        <div class="p-6">
          <el-form ref="formRef" :model="creator.data" label-width="8em" @submit.prevent>
            <div class="space-y-4">
              <el-form-item :rules="[{ required: true, message: '请选择保单号' }]" label="保单号" prop="policyNo">
                <el-select v-model="creator.data.policyNo" placeholder="请选择保单号">
                  <el-option v-for="item in SysDictionary.SinosurePolicyNo.entries" :key="item.code" :label="item.label" :value="item.code" />
                </el-select>
              </el-form-item>
              <el-form-item label="启运日期从" prop="departureDateFrom">
                <el-date-picker v-model="creator.data.departureDateFrom" type="date" value-format="YYYY-MM-DD" placeholder="请选择启运日期从" />
              </el-form-item>
              <el-form-item label="启运日期至" prop="departureDateTo">
                <el-date-picker v-model="creator.data.departureDateTo" type="date" value-format="YYYY-MM-DD" placeholder="请选择启运日期至" />
              </el-form-item>
            </div>
          </el-form>

          <div class="mt-6 text-center">
            <el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="save">保存并进入编辑</el-button>
          </div>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>

  <sinosure-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef } from 'vue';
import { Check, CircleCheck, Delete, Plus, Search, RefreshLeft } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import sinosureApi from '@/application/api/sinosureApi.ts';
import type { SinosureDto } from '@/application/model/dto/SinosureDto';
import type { SinosureQuery } from '@/application/model/query/SinosureQuery';
import SinosureEdit from '@/application/view/domain/sinosure/SinosureEdit.vue';
import SinosureService from '@/application/service/SinosureService.ts';

const formRef = useTemplateRef<FormInstance>('formRef');
const grid = useDataGrid<SinosureDto>();
const params = useDataGridParams<SinosureQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const creator = useDataEditor<SinosureDto>();

const departureDateRange = ref<[string, string] | null>(null);

const handleDepartureDateRangeChange = (val: [string, string] | null) => {
  if (val) {
    params.query.departureDateFrom = val[0];
    params.query.departureDateTo = val[1];
  } else {
    params.query.departureDateFrom = undefined;
    params.query.departureDateTo = undefined;
  }
};

const query = async (reset: boolean = false) => {
  try {
    if (reset) {
      params.reset();
      departureDateRange.value = null;
    }
    grid.startLoading();
    const result = await sinosureApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

function handleOpen(row: SinosureDto) {
  if (row?.id) openById(row.id);
}

function handleCreate() {
  creator.edit({
    policyNo: undefined,
    departureDateFrom: undefined,
    departureDateTo: undefined,
  });
}

async function save() {
  await formRef.value?.validate();
  try {
    creator.startWriting();
    const saved = await sinosureApi.save(creator.data);
    creator.close();
    openById(saved.id!);
    await query();
    notifier.messageSuccess('出口险单据已保存');
  } finally {
    creator.finishWriting();
  }
}

async function handleEffective(row: SinosureDto) {
  if (!SinosureService.canEffective(row)) {
    notifier.messageWarning('只有草稿可生效');
    return;
  }
  await notifier.messageConfirm('确定生效？');
  try {
    grid.startLoading();
    await sinosureApi.effective(row.id!);
    notifier.messageSuccess('生效成功');
    await query();
  } finally {
    grid.finishLoading();
  }
}

async function handleRevoke(row: SinosureDto) {
  if (!SinosureService.canRevoke(row)) {
    notifier.messageWarning('只有已生效可撤销');
    return;
  }
  await notifier.messageConfirm('确定撤销？');
  try {
    grid.startLoading();
    await sinosureApi.revoke(row.id!);
    notifier.messageSuccess('撤销成功');
    await query();
  } finally {
    grid.finishLoading();
  }
}

async function handleDelete(row: SinosureDto) {
  if (!SinosureService.canDelete(row)) {
    notifier.messageWarning('只有草稿可删除');
    return;
  }
  await notifier.messageConfirm('确定删除？');
  try {
    grid.startLoading();
    await sinosureApi.delete(row.id!);
    notifier.messageSuccess('删除成功');
    await query();
  } finally {
    grid.finishLoading();
  }
}

onBackToList(() => query());
onMounted(query);
</script>
