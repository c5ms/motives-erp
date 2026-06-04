<template>
  <app-page v-show="!id">
    <app-grid-view :grid="requestGrid" pagination query-form-label-width="6em" show-query-form @query="queryRequest">
      <template #form>
        <app-grid-param label="进口单号">
          <el-input v-model="requestGridParams.query.no" clearable placeholder="进口单号" />
        </app-grid-param>
        <app-grid-param label="货物类型">
          <app-dict-select v-model="requestGridParams.query.goodType" :dictionary="SysDictionary.GoodType" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="requestGridParams.query.status" :dictionary="SysDictionary.ImportOrderStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="创建日期" label-width="5em">
          <el-date-picker
            v-model="createDateRange"
            end-placeholder="结束日期"
            range-separator="至"
            start-placeholder="开始日期"
            type="daterange"
            value-format="YYYY-MM-DD"
            single-panel
            @change="handleCreateDateRangeChange"
          />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRequest()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryRequest(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="requestGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: ImportOrderDto[]) => requestGrid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="进口单号" prop="no" width="150" fixed="left" :formatter="appGridFormatter.link(handleOpenDetail)" />
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ImportOrderStatus)" />
          <el-table-column label="货物类型" prop="goodType" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.GoodType)" />
          <el-table-column label="物料数" prop="materialCount" width="80" align="center" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="总进口数量" prop="totalImportQty" width="100" align="right" :formatter="appGridFormatter.number(0)" />
          <el-table-column label="总金额" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="总毛重" prop="totalGrossWeight" width="100" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="总净重" prop="totalNetWeight" width="100" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="备注" prop="remark" min-width="150" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="创建时间" prop="createAt" width="180" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="{ row }">
              <el-button-group>
                <el-button :disabled="!row.$action?.submit" link type="primary" @click="handleSubmit(row)">提交</el-button>
                <el-button :disabled="!row.$action?.complete" link type="primary" @click="handleComplete(row)">完成</el-button>
                <el-button :disabled="!row.$action?.revoke" link type="warning" @click="handleRevoke(row)">撤销</el-button>
                <el-button :disabled="!row.$action?.delete" link type="danger" @click="handleDelete(row)">删除</el-button>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="创建进口单" width="600px">
      <app-editor-view :editor="creator" show-logs @save="save">
        <el-form ref="formRef" :model="creator.data" label-width="8em" @submit.prevent>
          <div class="p-6 space-y-4">
            <el-form-item :rules="[{ required: true, message: '往来账户必填' }]" label="往来账户" prop="companyId">
              <company-select v-model="creator.data.companyId" placeholder="请选择往来帐户" />
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model="creator.data.remark" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="请输入备注" />
            </el-form-item>
          </div>
          <div class="text-center">
            <el-button :loading="creator.isLoading" type="primary" @click="save">保存并进入编辑</el-button>
          </div>
        </el-form>
      </app-editor-view>
    </app-editor-window>
  </app-page>

  <import-order-detail v-if="!!id" :id="id" @deleted="backToList()" />
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import importOrderApi from '@/application/api/importOrderApi.ts';
import type { ImportOrderDto } from '@/application/model/dto/ImportOrderDto';
import type { ImportOrderQuery } from '@/application/model/query/ImportOrderQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import notifier from '@/framework/util/Notifier.ts';
import ImportOrderDetail from '@/application/view/domain/shipment/ImportOrderDetail.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';

const formRef = useTemplateRef<FormInstance>('formRef');
const requestGrid = useDataGrid<ImportOrderDto>();
const requestGridParams = useDataGridParams<ImportOrderQuery>({});
const creator = useDataEditor<ImportOrderDto>();
const { id, backToList, openById, onBackToList } = useOpenById();

const createDateRange = ref<[string, string] | null>(null);

const handleCreateDateRangeChange = (val: [string, string] | null) => {
  if (val) {
    requestGridParams.query.createDateFrom = val[0];
    requestGridParams.query.createDateTo = val[1];
  } else {
    requestGridParams.query.createDateFrom = undefined;
    requestGridParams.query.createDateTo = undefined;
  }
};

const queryRequest = async (reset: boolean = false) => {
  try {
    if (reset) {
      requestGridParams.reset();
      createDateRange.value = null;
    }
    requestGrid.startLoading();
    const result = await importOrderApi.query(requestGridParams.query, requestGrid.page);
    requestGrid.updatePage(result);
  } finally {
    requestGrid.finishLoading();
  }
};

function handleOpenDetail(row: ImportOrderDto) {
  if (row?.id) openById(row.id);
}

function handleCreate() {
  creator.edit({
    companyId: undefined,
    remark: undefined,
  });
}

async function save() {
  await formRef.value?.validate();
  try {
    creator.startWriting();
    const saved = await importOrderApi.create(creator.data);
    creator.close();
    openById(saved.id!);
    await queryRequest();
    notifier.messageSuccess('进口单已创建');
  } finally {
    creator.finishWriting();
  }
}

async function handleSubmit(row: ImportOrderDto) {
  try {
    await notifier.messageConfirm('确定要提交该进口单吗？');
    await importOrderApi.submit(row.id!);
    notifier.messageSuccess('提交成功');
    await queryRequest();
  } catch (e) {
    if (e !== 'cancel') {
      notifier.messageError((e as Error).message || '提交失败');
    }
  }
}

async function handleComplete(row: ImportOrderDto) {
  try {
    await notifier.messageConfirm('确定要完成该进口单吗？');
    await importOrderApi.complete(row.id!);
    notifier.messageSuccess('完成成功');
    await queryRequest();
  } catch (e) {
    if (e !== 'cancel') {
      notifier.messageError((e as Error).message || '完成失败');
    }
  }
}

async function handleRevoke(row: ImportOrderDto) {
  try {
    await notifier.messageConfirm('确定要撤销该进口单吗？');
    await importOrderApi.revoke(row.id!);
    notifier.messageSuccess('撤销成功');
    await queryRequest();
  } catch (e) {
    if (e !== 'cancel') {
      notifier.messageError((e as Error).message || '撤销失败');
    }
  }
}

async function handleDelete(row: ImportOrderDto) {
  try {
    await notifier.messageConfirm('确定要删除该进口单吗？');
    await importOrderApi.delete(row.id!);
    notifier.messageSuccess('删除成功');
    await queryRequest();
  } catch (e) {
    if (e !== 'cancel') {
      notifier.messageError((e as Error).message || '删除失败');
    }
  }
}

onBackToList(() => queryRequest());
onMounted(queryRequest);
</script>