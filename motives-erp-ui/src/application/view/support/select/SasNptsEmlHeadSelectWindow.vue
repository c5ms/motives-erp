<template>
  <el-dialog v-model="visible" append-to-body width="80%" title="选择加贸手册" @close="handleClose">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="handbookGrid" pagination query-form-label-width="6em" show-query-form @query="queryHandbook">
        <template #form>
          <app-grid-param label="预录入统一编号">
            <el-input v-model="handbookGridParams.query.seqNo" clearable placeholder="预录入统一编号"/>
          </app-grid-param>
          <app-grid-param label="手册编号">
            <el-input v-model="handbookGridParams.query.emlNo" clearable placeholder="手册编号"/>
          </app-grid-param>
          <app-grid-param label="经营企业名称">
            <el-input v-model="handbookGridParams.query.bizopEtpsNm" clearable placeholder="经营企业名称"/>
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryHandbook()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryHandbook(true)">重置</el-button>
        </template>

        <template #data>
          <el-table
            :data="handbookGrid.rows"
            border
            height="100%"
            highlight-current-row
            row-key="id"
            show-overflow-tooltip
            @row-dblclick="handleSelectHandbook"
          >
            <el-table-column label="预录入统一编号" prop="seqNo" width="160" show-overflow-tooltip :formatter="appGridFormatter.link(handleSelectHandbook)"/>
            <el-table-column label="手册编号" prop="emlNo" width="140" show-overflow-tooltip/>
            <el-table-column label="收发货企业名称" prop="rcvgdEtpsNm" min-width="160" show-overflow-tooltip/>
            <el-table-column label="状态" prop="status" width="100">
              <template #default="{ row }">
                <app-dict-render :dictionary="SysDictionary.SasNptsEmlHeadStatus" :value="row.status"/>
              </template>
            </el-table-column>
            <el-table-column label="加工厂" prop="factory" width="140" show-overflow-tooltip>
              <template #default="{ row }">
                {{ row.factory?.shortName || row.factory?.name || '-' }}
              </template>
            </el-table-column>
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { watch } from 'vue';
import { Search, RefreshLeft } from '@element-plus/icons-vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import sasNptsEmlApi from '@/application/api/sasNptsEmlApi.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { SasNptsEmlQuery } from '@/application/model/query/SasNptsEmlQuery.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SasNptsEmlHeadStatus from '@/application/model/enums/SasNptsEmlHeadStatus.ts';

const emits = defineEmits<{
  change: [handbook: SasNptsEmlHeadDto | null];
}>();

const visible = defineModel<boolean>();

const handbookGrid = useDataGrid<SasNptsEmlHeadDto>();
const handbookGridParams = useDataGridParams<SasNptsEmlQuery>({});

const applyDefaultFilters = () => {
  // 新建排产选择手册：默认仅展示“已生效”的手册
  handbookGridParams.query.status = SasNptsEmlHeadStatus.EFFECTIVE.name;
};

const queryHandbook = async (reset = false) => {
  try {
  if (reset) handbookGridParams.reset();
  applyDefaultFilters();
  handbookGrid.startLoading();
  const result = await sasNptsEmlApi.query(handbookGridParams.query, handbookGrid.pagination);
  handbookGrid.updatePage(result);
  } finally {
  handbookGrid.finishLoading();
  }
};

const handleSelectHandbook = (row: SasNptsEmlHeadDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, (newVal) => {
  if (newVal) {
    applyDefaultFilters();
    queryHandbook();
  }
});
</script>
