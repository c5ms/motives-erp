<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="8em" show-query-form @query="query">
      <template #title>
        <span class="font-medium">核注清单</span>
      </template>
      <template #form>
        <app-grid-param label="清单编号">
          <el-input v-model="gridParams.query.bondInvtNo" clearable placeholder="清单编号"/>
        </app-grid-param>
        <app-grid-param label="预录入统一编号">
          <el-input v-model="gridParams.query.seqNo" clearable placeholder="预录入统一编号"/>
        </app-grid-param>
        <app-grid-param label="备案编号">
          <el-input v-model="gridParams.query.putrecNo" clearable placeholder="备案编号"/>
        </app-grid-param>
        <app-grid-param label="经营企业名称">
          <el-input v-model="gridParams.query.bizopEtpsNm" clearable placeholder="经营企业名称"/>
        </app-grid-param>
        <app-grid-param label="申报企业名称">
          <el-input v-model="gridParams.query.dclEtpsNm" clearable placeholder="申报企业名称"/>
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Upload" type="primary" @click="triggerImport()">导入</el-button>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
        <input ref="importInputRef" accept=".xls,.xlsx,.pdf" type="file" style="display: none" @change="handleImportFile"/>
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
          <el-table-column label="清单编号" prop="bondInvtNo" width="180" show-overflow-tooltip :formatter="appGridFormatter.link((row: SasInvtHeadDto) => row.id != null && openById(row.id))"/>
          <el-table-column label="预录入统一编号" prop="seqNo" width="180" show-overflow-tooltip/>
          <el-table-column label="备案编号" prop="putrecNo" width="160" show-overflow-tooltip/>
          <el-table-column label="清单类型" prop="invtType" width="110" align="center" show-overflow-tooltip/>
          <el-table-column label="进出口标识" prop="impexpMark" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SasInvtHeadImpexpType)"/>
          <el-table-column label="料件成品标识" prop="mtpckEndprdMark" width="110" align="center" :formatter="appGridFormatter.dict(SysDictionary.SasInvtHeadListType)"/>
          <el-table-column label="经营企业名称" prop="bizopEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="收货企业名称" prop="rcvgdEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="申报企业名称" prop="dclEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="对应报关单编号" prop="entryNo" width="160" show-overflow-tooltip/>
          <el-table-column label="清单申报时间" prop="invtDclTime" width="140"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="90">
            <el-button :icon="Delete" type="danger" @click.stop="handleDelete(row)">删除</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <sas-invt-head-edit v-if="id" :id="id" @back="backToList"/>
</template>

<script lang="ts" setup>
import {onMounted, ref} from 'vue';
import {Delete, RefreshLeft, Search, Upload} from "@element-plus/icons-vue";
import sasInvtHeadApi from '@/application/api/sasInvtHeadApi.ts';
import type {SasInvtHeadDto} from '@/application/model/dto/SasInvtHeadDto.ts';
import type {SasInvtHeadQuery} from '@/application/model/query/SasInvtHeadQuery.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import {useOpenById} from '@/framework/util/useOpenById.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SasInvtHeadEdit from '@/application/view/domain/customs/SasInvtHeadEdit.vue';
import Notifier from '@/framework/util/Notifier.ts';
import SysDictionary from "@/application/dictionary/SysDictionary.ts";

const grid = useDataGrid<SasInvtHeadDto>();
const gridParams = useDataGridParams<SasInvtHeadQuery>({});
const {id, backToList, openById, onBackToList} = useOpenById();
const importInputRef = ref<HTMLInputElement | null>(null);

const query = async (reset = false) => {
  if (reset) gridParams.reset();
  grid.startLoading();
  try {
    const result = await sasInvtHeadApi.query(gridParams.query, grid.pagination);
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
    const msg = await sasInvtHeadApi.importExcel(file);
    if (msg && msg.startsWith('导入成功')) {
      Notifier.messageSuccess(msg);
      await query();
    } else {
      Notifier.messageWarning(msg || '导入失败');
    }
  } catch (err) {
    Notifier.messageError((err as Error).message || '导入失败');
  }
};

const handleDelete = async (row: SasInvtHeadDto) => {
  if (row.id == null) return;
  await Notifier.messageConfirm('确认删除该核注清单吗？删除后表体数据一并清除。');
  try {
    await sasInvtHeadApi.delete(row.id);
    Notifier.messageSuccess('删除成功');
    await query();
  } catch (err) {
    Notifier.messageError((err as Error).message || '删除失败');
  }
};

onBackToList(() => query());
onMounted(query);
</script>

