<template>
  <app-page>
    <app-grid-view :grid="transferGrid" pagination show-query-form @query="querySchedule">

      <template #form>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="transferGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="transferGridParams.query.styleId" clearable placeholder="请选择款式"/>
        </app-grid-param>
        <app-grid-param label="订单编号">
          <el-input v-model.trim="transferGridParams.query.bulkOrderNo" clearable placeholder="请输入订单编号"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="transferGridParams.query.transferStatus" :dictionary="SysDictionary.MaterialTransferScheduleStatus" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart"/>
          <span>调拨跟踪</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySchedule()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="querySchedule(true)">重置</el-button>
      </template>

      <template #data>
        <el-table
          :data="transferGrid.rows"
          height="100%"
          highlight-current-row
          row-key="id"
          border
          @current-change="(selection:MaterialTransferScheduleDto)=>current=selection"
        >
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="状态" prop="transferStatus" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialTransferScheduleStatus)"/>
          <el-table-column label="客户" prop="customer.shortName" min-width="100"/>
          <el-table-column label="大货订单" v-slot="{row}" min-width="140">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column label="供应商" prop="supplier.shortName" min-width="120"/>
          <el-table-column label="开票品名" prop="material.invoiceName" min-width="150" show-overflow-tooltip />
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" show-overflow-tooltip />
          <el-table-column label="客户品号" prop="material.customerArticle" width="120" show-overflow-tooltip />
          <el-table-column label="规格" prop="material.specification" width="100" show-overflow-tooltip />
          <el-table-column label="颜色" prop="material.color" width="80" show-overflow-tooltip />
          <el-table-column label="调出位置" prop="originalFactory.shortName" width="120" show-overflow-tooltip/>
          <el-table-column label="调入位置" prop="receiveFactory.shortName" width="120" show-overflow-tooltip/>
          <el-table-column label="调拨数量" prop="transferQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="收料情况" v-slot="{row}" width="180">
            <div class="flex items-center space-x-2">
              <progress-line :total="row.transferQty || 0" :value="getReceivedQtyInPurchaseUnit(row)" warning-if-overflow/>
              <span class="text-xs whitespace-nowrap">{{ utils.formatter.number(getReceivedQtyInPurchaseUnit(row), {digits: 0}) }}/{{ utils.formatter.number(row.transferQty, {digits: 0}) }}</span>
            </div>
          </el-table-column>
          <el-table-column label="调拨单" min-width="160" v-slot="{row}">
            <stock-transfer-order-link v-if="row.stockTransferOrder?.id" :id="row.stockTransferOrder.id" :no="row.stockTransferOrder.no"/>
            <div v-else class="flex items-center space-x-2">
              <span class="text-gray-400">未入</span>
              <el-button :icon="Document" link size="small" type="primary" @click="handleCreateTransferOrder(row)">做调拨单</el-button>
            </div>
          </el-table-column>
          <el-table-column label="单价" prop="unitPrice" width="80" align="right" />
          <el-table-column label="备注" prop="remark" min-width="120" show-overflow-tooltip />
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="80">
            <el-button :disabled="!MaterialTransferScheduleService.canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {Delete, Document, RefreshLeft, Search, ShoppingCart} from "@element-plus/icons-vue";
import {ref} from "vue";
import {useRouter} from "vue-router";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import materialTransferScheduleApi from "@/application/api/materialTransferScheduleApi.ts";
import type {MaterialTransferScheduleDto} from "@/application/model/dto/MaterialTransferScheduleDto";
import type {MaterialTransferScheduleQuery} from "@/application/model/query/MaterialTransferScheduleQuery";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import utils from "@/framework/util/Utils.ts";
import MaterialTransferScheduleService from "@/application/service/MaterialTransferScheduleService.ts";
import Notifier from "@/framework/util/Notifier.ts";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import StockTransferOrderLink from "@/application/view/support/link/StockTransferOrderLink.vue";
import {putQuickActions} from "@/framework/util/QuickActions.ts";
import {SystemConsts} from "@/application/common/SystemConsts.ts";
import {SystemPages} from "@/application/common/SystemPages.ts";

const router = useRouter();
const transferGrid = useDataGrid<MaterialTransferScheduleDto>();
const transferGridParams = useDataGridParams<MaterialTransferScheduleQuery>({});
const current = ref<MaterialTransferScheduleDto>();

const getReceivedQtyInPurchaseUnit = (row: MaterialTransferScheduleDto) => {
  if (!row.receivedQty || !row.material?.conversionRate || row.material.conversionRate <= 0) {
    return 0;
  }
  return row.receivedQty / row.material.conversionRate;
};

const querySchedule = async (reset: boolean = false) => {
  try {
    reset && transferGridParams.reset();
    transferGrid.startLoading();
    const result = await materialTransferScheduleApi.query(transferGridParams.query, transferGrid.pagination);
    transferGrid.updatePage(result);
  } finally {
    transferGrid.finishLoading();
  }
};

const handleDelete = async (row: MaterialTransferScheduleDto) => {
  if (!row.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该调拨计划吗？');
    transferGrid.startLoading();
    await materialTransferScheduleApi.deleteSchedule(row.id);
    Notifier.messageSuccess('删除成功');
    await querySchedule();
  } finally {
    transferGrid.finishLoading();
  }
};

const handleCreateTransferOrder = (schedule: MaterialTransferScheduleDto) => {
  if (!schedule.originalFactoryId && !schedule.receiveFactoryId) {
    Notifier.messageWarning('请先设置调出工厂和调入工厂');
    return;
  }
  putQuickActions(SystemConsts.quick_action_create_transfer_order, {
    scheduleId: schedule.id,
    originalFactoryId: schedule.originalFactoryId ?? schedule.originalFactory?.id,
    receiveFactoryId: schedule.receiveFactoryId ?? schedule.receiveFactory?.id,
  });
  router.push({name: SystemPages.stock_transfer_order_mgr});
};

querySchedule();
</script>

