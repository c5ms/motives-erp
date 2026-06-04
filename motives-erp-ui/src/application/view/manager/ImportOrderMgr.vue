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
      </template>

      <template #buttons>
        <el-button :icon="Plus" type="primary" @click="handleCreate">创建进口单</el-button>
        <el-button :icon="Search" type="primary" @click="queryRequest()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryRequest(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="requestGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: ImportOrderDto[]) => requestGrid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="进口单号" prop="no" width="150" fixed="left" :formatter="appGridFormatter.link(handleOpenDetail)" />
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ImportOrderStatus)" />
          <el-table-column label="货物类型" prop="goodType" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.GoodType)" />
          <el-table-column label="备注" prop="remark" min-width="150" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="创建时间" prop="createAt" width="180" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="{ row }">
              <el-button v-if="canSubmit(row)" link type="primary" @click="handleSubmit(row)">提交</el-button>
              <el-button v-if="canComplete(row)" link type="primary" @click="handleComplete(row)">完成</el-button>
              <el-button v-if="canRevoke(row)" link type="primary" @click="handleRevoke(row)">撤销</el-button>
              <el-button v-if="canDelete(row)" link type="danger" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <import-order-detail v-if="!!id" :id="id" @deleted="backToList()" />
</template>

<script lang="ts" setup>
import { onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import importOrderApi from '@/application/api/importOrderApi.ts';
import type { ImportOrderDto } from '@/application/model/dto/ImportOrderDto';
import type { ImportOrderQuery } from '@/application/model/query/ImportOrderQuery';
import ImportOrderStatus from '@/application/model/enums/ImportOrderStatus.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import ImportOrderDetail from '@/application/view/domain/shipment/ImportOrderDetail.vue';

const requestGrid = useDataGrid<ImportOrderDto>();
const requestGridParams = useDataGridParams<ImportOrderQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();

const queryRequest = async (reset: boolean = false) => {
  try {
    reset && requestGridParams.reset();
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
  openById(0);
}

// 规则：仅草稿可提交
function canSubmit(row: ImportOrderDto): boolean {
  return row.status === ImportOrderStatus.DRAFT.name;
}

// 规则：仅已提交可完成
function canComplete(row: ImportOrderDto): boolean {
  return row.status === ImportOrderStatus.SUBMITTED.name;
}

// 规则：仅已提交可撤销
function canRevoke(row: ImportOrderDto): boolean {
  return row.status === ImportOrderStatus.SUBMITTED.name;
}

// 规则：仅草稿可删除
function canDelete(row: ImportOrderDto): boolean {
  return row.status === ImportOrderStatus.DRAFT.name;
}

async function handleSubmit(row: ImportOrderDto) {
  try {
    await ElMessageBox.confirm('确定要提交该进口单吗？', '提示', { type: 'warning' });
    await importOrderApi.submit(row.id!);
    ElMessage.success('提交成功');
    queryRequest();
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e);
    }
  }
}

async function handleComplete(row: ImportOrderDto) {
  try {
    await ElMessageBox.confirm('确定要完成该进口单吗？', '提示', { type: 'warning' });
    await importOrderApi.complete(row.id!);
    ElMessage.success('完成成功');
    queryRequest();
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e);
    }
  }
}

async function handleRevoke(row: ImportOrderDto) {
  try {
    await ElMessageBox.confirm('确定要撤销该进口单吗？', '提示', { type: 'warning' });
    await importOrderApi.revoke(row.id!);
    ElMessage.success('撤销成功');
    queryRequest();
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e);
    }
  }
}

async function handleDelete(row: ImportOrderDto) {
  try {
    await ElMessageBox.confirm('确定要删除该进口单吗？', '提示', { type: 'warning' });
    await importOrderApi.delete(row.id!);
    ElMessage.success('删除成功');
    queryRequest();
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e);
    }
  }
}

onBackToList(() => queryRequest());
onMounted(queryRequest);
</script>