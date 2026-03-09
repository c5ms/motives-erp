<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="8em" show-query-form @query="query">
      <template #title>
        <span class="font-medium">加贸手册</span>
      </template>
      <template #form>
        <app-grid-param label="预录入统一编号">
          <el-input v-model="gridParams.query.seqNo" clearable placeholder="预录入统一编号"/>
        </app-grid-param>
        <app-grid-param label="手册编号">
          <el-input v-model="gridParams.query.emlNo" clearable placeholder="手册编号"/>
        </app-grid-param>
        <app-grid-param label="经营企业名称">
          <el-input v-model="gridParams.query.bizopEtpsNm" clearable placeholder="经营企业名称"/>
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Upload" type="primary" @click="triggerImport()">导入</el-button>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="query(true)">重置</el-button>
        <input ref="importInputRef" accept=".xls,.xlsx" type="file" style="display: none" @change="handleImportFile"/>
      </template>

      <template #data>
        <el-table
          :data="grid.rows"
          border
          height="100%"
          highlight-current-row
          row-key="id"
          show-overflow-tooltip
        >
          <el-table-column label="预录入统一编号" prop="seqNo" width="160" show-overflow-tooltip/>
          <el-table-column label="手册编号" prop="emlNo" width="140" show-overflow-tooltip :formatter="appGridFormatter.link((row: SasNptsEmlHeadDto) => row.id != null && openById(row.id))"/>
          <el-table-column label="手册类型" prop="emlType" width="90"/>
          <el-table-column label="经营企业名称" prop="bizopEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="收发货企业名称" prop="rcvgdEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="申报企业名称" prop="dclEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="申报时间" prop="dclTime" width="110" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="90">
            <el-button :icon="Delete" type="danger" @click.stop="handleDelete(row)">删除</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <sas-npts-eml-edit v-if="id" :id="id" @back="backToList"/>
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import { Delete, Search, Undo, Upload } from '@icon-park/vue-next';
import sasNptsEmlApi from '@/application/api/sasNptsEmlApi.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { SasNptsEmlQuery } from '@/application/model/query/SasNptsEmlQuery.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import { SystemFormats } from '@/application/common/const.ts';
import SasNptsEmlEdit from '@/application/view/domain/customs/SasNptsEmlEdit.vue';
import Notifier from '@/framework/util/Notifier.ts';

const grid = useDataGrid<SasNptsEmlHeadDto>();
const gridParams = useDataGridParams<SasNptsEmlQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const importInputRef = ref<HTMLInputElement | null>(null);

const query = async (reset = false) => {
  if (reset) gridParams.reset();
  grid.startLoading();
  try {
    const result = await sasNptsEmlApi.query(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const triggerImport = () => {
  importInputRef.value?.click();
};

const handleImportFile = async (e: Event) => {
  const target = e.target as HTMLInputElement;
  const file = target.files?.[0];
  if (!file) return;
  target.value = '';
  try {
    const result = await sasNptsEmlApi.importExcel(file);
    if (result?.success) {
      Notifier.messageSuccess(`导入成功：料件${result.imgCount ?? 0}条，成品${result.exgCount ?? 0}条，单耗${result.consumeCount ?? 0}条`);
      await query();
    } else {
      Notifier.messageWarning(result?.message || '导入失败');
    }
  } catch (err) {
    Notifier.messageError((err as Error).message || '导入失败');
  }
};

const handleDelete = async (row: SasNptsEmlHeadDto) => {
  if (row.id == null) return;
  await Notifier.messageConfirm('确认删除该加贸手册吗？删除后表体数据一并清除。');
  try {
    await sasNptsEmlApi.delete(row.id);
    Notifier.messageSuccess('删除成功');
    await query();
  } catch (err) {
    Notifier.messageError((err as Error).message || '删除失败');
  }
};

onBackToList(() => query());
onMounted(query);
</script>
