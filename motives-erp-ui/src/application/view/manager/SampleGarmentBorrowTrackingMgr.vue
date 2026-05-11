<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="操作时间">
          <el-date-picker
            v-model="gridParams.query.operationTimeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            :value-format="SystemConsts.format_datetime"
            style="width: 100%"
          />
        </app-grid-param>
        <app-grid-param label="借样单号">
          <el-input v-model.trim="gridParams.query.borrowNoKeyword" clearable placeholder="模糊匹配" />
        </app-grid-param>
        <app-grid-param label="款号">
          <el-input v-model.trim="gridParams.query.styleNoKeyword" clearable placeholder="模糊匹配" />
        </app-grid-param>
        <app-grid-param label="借样人">
          <el-input v-model.trim="gridParams.query.borrowerKeyword" clearable placeholder="模糊匹配" />
        </app-grid-param>
        <app-grid-param label="操作类型">
          <app-dict-select v-model="gridParams.query.operationType" :dictionary="SysDictionary.SampleGarmentBorrowRecordType" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="Operation" />
          <span>借样跟踪</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" height="100%" border row-key="id">
          <el-table-column label="借样单号" width="150">
            <template #default="{ row }">
              <sample-garment-borrow-link :id="row.borrowId" :no="row.borrowNo" />
            </template>
          </el-table-column>
          <el-table-column label="借样人" prop="borrower" width="100" />
          <el-table-column label="款号" prop="styleNo" width="120" />
          <el-table-column label="颜色" prop="color" width="100" />
          <el-table-column label="尺码" prop="size" width="80" />
          <el-table-column label="操作类型" width="100" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.SampleGarmentBorrowRecordType" :value="row.operationType" />
            </template>
          </el-table-column>
          <el-table-column label="数量" prop="qty" width="100" align="center" />
          <el-table-column label="备注" min-width="150">
            <template #default="{ row }">
              <span class="whitespace-pre-wrap">{{ row.remark || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作时间" width="180">
            <template #default="{ row }">
              <span>{{ row.operationTime || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作人" prop="operatorName" width="120" />
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import { Operation, RefreshLeft, Search } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppIcon from '@/framework/component/AppIcon.vue';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentApi.ts';
import type { SampleGarmentBorrowRecordDto, SampleGarmentBorrowRecordQuery } from '@/application/model/dto/SampleGarmentDto.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import SampleGarmentBorrowLink from '@/application/view/support/link/SampleGarmentBorrowLink.vue';
import { SystemConsts } from '@/application/common/SystemConsts.ts';
import { watch } from 'vue';

const grid = useDataGrid<SampleGarmentBorrowRecordDto>();
const gridParams = useDataGridParams<{ operationTimeRange?: [string, string] } & SampleGarmentBorrowRecordQuery>({});

watch(
  () => gridParams.query.operationTimeRange,
  (val) => {
    if (val && val.length === 2) {
      gridParams.query.operationTimeFrom = val[0];
      gridParams.query.operationTimeTo = val[1];
    } else {
      gridParams.query.operationTimeFrom = undefined;
      gridParams.query.operationTimeTo = undefined;
    }
  }
);

const query = async (reset: boolean = false) => {
  try {
    reset && gridParams.reset();
    grid.startLoading();
    const result = await sampleGarmentBorrowApi.queryRecords(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

query();
</script>