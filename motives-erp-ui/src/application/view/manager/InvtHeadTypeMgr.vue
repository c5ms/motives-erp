<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="8em" show-query-form @query="query">
      <template #title>
        <span class="font-medium">核注清单类型</span>
      </template>
      <template #form>
        <app-grid-param label="清单编号">
          <el-input v-model="gridParams.query.bondInvtNo" clearable placeholder="清单编号"/>
        </app-grid-param>
        <app-grid-param label="预录入统一编号">
          <el-input v-model="gridParams.query.seqNo" clearable placeholder="预录入统一编号"/>
        </app-grid-param>
        <app-grid-param label="经营企业名称">
          <el-input v-model="gridParams.query.bizopEtpsNm" clearable placeholder="经营企业名称"/>
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table
          :data="grid.rows"
          border
          height="100%"
          highlight-current-row
          row-key="id"
          show-overflow-tooltip
          @row-click="(row: InvtHeadTypeDto) => row.id != null && openById(row.id)"
        >
          <el-table-column label="清单编号" prop="bondInvtNo" width="180" show-overflow-tooltip/>
          <el-table-column label="预录入统一编号" prop="seqNo" width="180" show-overflow-tooltip/>
          <el-table-column label="经营企业名称" prop="bizopEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="收货企业名称" prop="rcvgdEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="申报企业名称" prop="dclEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="清单申报时间" prop="invtDclTime" width="140"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <invt-head-type-edit v-if="id" :id="id" @back="backToList"/>
</template>

<script lang="ts" setup>
import { onMounted } from 'vue';
import { Search, Undo } from '@icon-park/vue-next';
import invtHeadTypeApi from '@/application/api/invtHeadTypeApi.ts';
import type { InvtHeadTypeDto } from '@/application/model/dto/InvtHeadTypeDto.ts';
import type { InvtHeadTypeQuery } from '@/application/model/query/InvtHeadTypeQuery.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import { SystemFormats } from '@/application/common/const.ts';
import InvtHeadTypeEdit from '@/application/view/domain/customs/InvtHeadTypeEdit.vue';

const grid = useDataGrid<InvtHeadTypeDto>();
const gridParams = useDataGridParams<InvtHeadTypeQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();

const query = async (reset = false) => {
  if (reset) gridParams.reset();
  grid.startLoading();
  try {
    const result = await invtHeadTypeApi.query(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

onBackToList(() => query());
onMounted(query);
</script>

