<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="编号">
          <el-input v-model="params.query.no" clearable />
        </app-grid-param>
        <app-grid-param label="出货账户">
          <company-select v-model="params.query.companyId" clearable />
        </app-grid-param>
        <app-grid-param label="货物类型">
          <app-dict-select v-model="params.query.goodType" :dictionary="SysDictionary.DeliveryType" clearable />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.ShipmentBookingStatus" clearable />
        </app-grid-param>
        <app-grid-param label="计划入仓日期" label-width="6em">
          <el-date-picker
            v-model="warehouseDateRange"
            end-placeholder="结束日期"
            range-separator="至"
            start-placeholder="开始日期"
            type="daterange"
            value-format="YYYY-MM-DD"
            single-panel
            @change="handleWarehouseDateRangeChange"
          />
        </app-grid-param>
        <app-grid-param label="计划交货日期" label-width="6em">
          <el-date-picker
            v-model="shipmentDateRange"
            end-placeholder="结束日期"
            range-separator="至"
            start-placeholder="开始日期"
            type="daterange"
            value-format="YYYY-MM-DD"
            single-panel
            @change="handleShipmentDateRangeChange"
          />
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: ShipmentBookingDto[]) => grid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="编号" prop="no" width="130" fixed="left" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" width="100" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.ShipmentBookingStatus" :value="row.status" text />
            </template>
          </el-table-column>
          <el-table-column label="出货账户" prop="companyVo.shortName" width="120" />
          <el-table-column label="货物类型" prop="goodType" width="90" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.DeliveryType" :value="row.goodType" text />
            </template>
          </el-table-column>
          <el-table-column label="出货类型" prop="businessMode" width="110" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.BusinessMode" :value="row.businessMode" text />
            </template>
          </el-table-column>
          <el-table-column label="最终客户" prop="finalCustomerVo.shortName" width="150">
            <template #default="{ row }">
              <span>{{ row.finalCustomerVo?.shortName ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="起运港" prop="portOfLoading" width="90">
            <template #default="{ row }">
              <span>{{ BizDictionary.Port.findLabel(row.portOfLoading) || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="目的港" prop="portOfDestination" width="90">
            <template #default="{ row }">
              <span class="font-bold text-blue-600">{{ BizDictionary.Port.findLabel(row.portOfDestination) || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="箱型箱量" width="120" align="center">
            <template #default="{ row }">
              <span>{{ row.containerType && row.containerQuantity ? `${row.containerType} × ${row.containerQuantity}` : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="预估数量" prop="totalEstimatedQty" width="90" align="right">
            <template #default="{ row }">
              <span>{{ row.totalEstimatedQty ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="实际数量" prop="totalActualQty" width="90" align="right">
            <template #default="{ row }">
              <span>{{ row.totalActualQty ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="入仓日期" prop="warehouseDate" width="105" align="center" />
          <el-table-column label="提单号" prop="billOfLadingNo" width="120" align="center">
            <template #default="{ row }">
              <span>{{ row.billOfLadingNo || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="离港时间" prop="departureDate" width="110" align="center">
            <template #default="{ row }">
              <span>{{ row.departureDate || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="进仓编号" prop="warehouseNo" width="120" align="center">
            <template #default="{ row }">
              <span>{{ row.warehouseNo || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="发票号" prop="invoiceNos" min-width="150">
            <template #default="{ row }">
              <span>{{ row.invoiceNos?.join(', ') || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="100" />
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
  <shipment-booking-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import { Search, RefreshLeft } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { ShipmentBookingQuery } from '@/application/model/query/ShipmentBookingQuery';
import ShipmentBookingEdit from '@/application/view/domain/delivery/ShipmentBookingEdit.vue';

const grid = useDataGrid<ShipmentBookingDto>();
const params = useDataGridParams<ShipmentBookingQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();

const warehouseDateRange = ref<[string, string] | null>(null);
const shipmentDateRange = ref<[string, string] | null>(null);

const handleWarehouseDateRangeChange = (val: [string, string] | null) => {
  if (val) {
    params.query.warehouseDateFrom = val[0];
    params.query.warehouseDateTo = val[1];
  } else {
    params.query.warehouseDateFrom = undefined;
    params.query.warehouseDateTo = undefined;
  }
};

const handleShipmentDateRangeChange = (val: [string, string] | null) => {
  if (val) {
    params.query.shipmentDateFrom = val[0];
    params.query.shipmentDateTo = val[1];
  } else {
    params.query.shipmentDateFrom = undefined;
    params.query.shipmentDateTo = undefined;
  }
};

const query = async (reset: boolean = false) => {
  try {
    if (reset) {
      params.reset();
      warehouseDateRange.value = null;
      shipmentDateRange.value = null;
    }
    grid.startLoading();
    const result = await shipmentBookingApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

function handleOpen(row: ShipmentBookingDto) {
  if (row?.id) openById(row.id);
}

onBackToList(() => query());
onMounted(query);
</script>
