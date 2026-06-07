<template>
  <app-page v-show="!id">
    <app-grid-view :grid="requestGrid" pagination query-form-label-width="6em" show-query-form @query="queryRequest">
      <template #form>
        <app-grid-param label="出口单号">
          <el-input v-model="requestGridParams.query.no" clearable placeholder="出口单号" />
        </app-grid-param>
        <app-grid-param label="发票号">
          <el-input v-model="requestGridParams.query.invoiceNo" clearable placeholder="发票号" />
        </app-grid-param>
        <app-grid-param label="大货单号">
          <el-input v-model="requestGridParams.query.bulkOrderNo" clearable placeholder="大货单号" />
        </app-grid-param>
        <app-grid-param label="买方客户">
          <customer-select-v2 v-model="requestGridParams.query.buyerCustomerId" clearable placeholder="买方客户" />
        </app-grid-param>
        <app-grid-param label="启运港">
          <app-dict-select v-model="requestGridParams.query.portOfLoading" :dictionary="bizDictionary.Port" clearable placeholder="启运港" />
        </app-grid-param>
        <app-grid-param label="目的港">
          <app-dict-select v-model="requestGridParams.query.portOfDestination" :dictionary="bizDictionary.Port" clearable placeholder="目的港" />
        </app-grid-param>
        <app-grid-param label="出口日期" label-width="5em">
          <app-date-range v-model:end="requestGridParams.query.exportDateTo" v-model:start="requestGridParams.query.exportDateFrom" picker-type="daterange" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="requestGridParams.query.status" :dictionary="SysDictionary.ExportOrderStatus" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRequest()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryRequest(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="requestGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: ExportOrderDto[]) => requestGrid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="出口单号" prop="no" width="130" fixed="left" :formatter="appGridFormatter.link(handleOpenDetail)" />
          <el-table-column label="出货单号" prop="bulkShipmentOrderVo.no" width="130" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="状态" prop="status" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.ExportOrderStatus)" />
          <el-table-column label="出口日期" prop="exportDate" width="105" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="买方" width="100">
            <template #default="{ row }">
              <span v-if="row.buyerType === 'CUSTOMER'">{{ row.buyerCustomerVo?.shortName || '-' }}</span>
              <span v-else-if="row.buyerType === 'COMPANY'">{{ row.buyerCompanyVo?.shortName || '-' }}</span>
              <span v-else-if="row.buyerType === 'FACTORY'">{{ row.buyerFactoryVo?.name || '-' }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="最终客户" prop="finalCustomerVo.shortName" width="150">
            <template #default="{ row }">
              <span>{{ row.finalCustomerVo?.shortName ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="卖方" prop="seller.shortName" width="95" :formatter="appGridFormatter.onEmpty('-')" />
          
          <el-table-column label="业务模式" prop="businessMode" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.BusinessMode)" />
          <el-table-column label="货物类型" prop="deliveryType" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
          <el-table-column label="价格条款" prop="incoterms" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.Incoterms)" />
          <el-table-column label="启运港" prop="portOfLoading" width="90" :formatter="appGridFormatter.dict(bizDictionary.Port)" />
          <el-table-column label="目的港" prop="portOfDestination" width="90" :formatter="appGridFormatter.dict(bizDictionary.Port)" />
          <el-table-column label="发票号" prop="invoiceNo" min-width="140" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="总毛重" prop="totalGrossWeight" width="75" align="right" />
          <el-table-column label="总净重" prop="totalNetWeight" width="75" align="right" />
          <el-table-column label="总纸箱" prop="totalCarton" width="75" align="right" />
          <el-table-column label="总体积" prop="totalVolume" width="75" align="right" />
          <el-table-column label="总价值" prop="totalValue" width="110" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="备注" prop="remark" min-width="90" show-overflow-tooltip />
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <export-order-edit v-if="!!id" :id="id" @deleted="backToList()" />
</template>

<script lang="ts" setup>
import { onMounted } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import exportOrderApi from '@/application/api/exportOrderApi.ts';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { ExportOrderQuery } from '@/application/model/query/ExportOrderQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';

import ExportOrderEdit from '@/application/view/domain/delivery/ExportOrderEdit.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import AppDateRange from '@/framework/component/AppDateRange.vue';

const requestGrid = useDataGrid<ExportOrderDto>();
const requestGridParams = useDataGridParams<ExportOrderQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();



const queryRequest = async (reset: boolean = false) => {
  try {
    reset && requestGridParams.reset();
    requestGrid.startLoading();
    const result = await exportOrderApi.query(requestGridParams.query, requestGrid.page);
    requestGrid.updatePage(result);
  } finally {
    requestGrid.finishLoading();
  }
};

function handleOpenDetail(row: ExportOrderDto) {
    if (row?.id) openById(row.id);
  }

  onBackToList(() => queryRequest());
  onMounted(queryRequest);
</script>
