<template>
  <app-page>
    <app-grid-view :grid="transferGrid" pagination show-query-form @query="queryTransfer">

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
        <app-grid-param label="调拨交期" label-width="4em">
          <app-date-range
            v-model:start="transferGridParams.query.deliveryDateFrom"
            v-model:end="transferGridParams.query.deliveryDateTo"
            picker-type="daterange"
          />
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart"/>
          <span>调拨跟踪</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryTransfer()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryTransfer(true)">重置</el-button>
      </template>

      <template #data>
        <el-table
          :data="transferGrid.rows"
          height="100%"
          highlight-current-row
          row-key="id"
          @current-change="(selection:MaterialTransferDto)=>current=selection"
        >
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="款名" prop="style.styleName" width="150"/>
          <el-table-column label="单据" v-slot="{row}" min-width="200">
            <div class="rich-cell-box h-17">
              <div v-if="row.inventoryTransferOrderNo" class="font-semibold space-x-2">
                <inventory-transfer-order-link :transfer-id="row.inventoryTransferOrderId" :transfer-no="row.inventoryTransferOrderNo"/>
                <app-dict-render v-if="row.inventoryTransferOrderStatus" :dictionary="SysDictionary.InventoryTransferOrderStatus" :value="row.inventoryTransferOrderStatus"/>
              </div>
              <div v-else class="flex items-center space-x-2">
                <span class="text-gray-500">未做调拨</span>
                <el-button :icon="Switch" link size="small" type="primary" @click="handleCreateTransfer(row)">做调拨</el-button>
              </div>
              <div v-if="row.unitPrice" class="text-xs text-orange-500">
                <span>单价：</span>
                {{ formatMoney(row.unitPrice, row.currency) }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
                /
                {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}
              </div>
              <div v-if="row.unitPrice && row.transferQty" class="text-xs text-orange-500">
                <span>共计：</span>
                {{ formatMoney((row.unitPrice || 0) * (row.transferQty || 0), row.currency) }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
              </div>
            </div>
          </el-table-column>
          <el-table-column label="客户" v-slot="{row}" min-width="150">
            <customer-cell :customer="row.customer" border/>
          </el-table-column>
          <el-table-column label="业务" v-slot="{row}" min-width="260">
            <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border/>
            <material-purchase-order-cell v-if="row.purchaseOrder" :order="row.purchaseOrder" border/>
          </el-table-column>
          <el-table-column label="调拨物料" v-slot="{row}" min-width="300">
            <material-cell :columns="2" :material="row.material" show-main border/>
          </el-table-column>
          <el-table-column label="调拨位置" v-slot="{row}" min-width="150">
            <div v-if="row.locationType === InventoryLocationType.FACTORY.name && row.inventorySourceFactory">
              <factory-cell :factory="row.inventorySourceFactory" show-biz-type border/>
            </div>
            <div v-else-if="row.originalFactory">
              <factory-cell :factory="row.originalFactory" show-biz-type border/>
            </div>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="收料位置" v-slot="{row}" min-width="150">
            <div v-if="row.targetLocationType === InventoryLocationType.FACTORY.name && row.inventoryTargetFactory">
              <factory-cell :factory="row.inventoryTargetFactory" show-biz-type border/>
            </div>
            <div v-else-if="row.receiveFactory">
              <factory-cell :factory="row.receiveFactory" show-biz-type border/>
            </div>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="收料情况" v-slot="{row}" width="280">
            <div class="rich-cell-box">
              <div class="flex items-center space-x-1 justify-between">
                <progress-line :total="row.transferQty || 0" :value="getReceivedQtyInPurchaseUnit(row)" warning-if-overflow/>
              </div>
              <div class="text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">交期：{{ row.deliveryDate }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <template v-if="row.material?.conversionRate && row.material.conversionRate > 1">
                    <span class="text-gray-500">数量：</span>
                    <span class="text-gray-800 font-semibold">
                      {{ utils.formatter.number((row.transferQty || 0) * row.material.conversionRate, {digits: 2}) }}
                      {{ BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) }}
                    </span>
                  </template>
                </div>
              </div>
              <div class="text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">调拨：</span>
                  <span class="text-gray-800 font-semibold">
                    {{ utils.formatter.number(row.transferQty, {digits: 2}) || '' }}
                    {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}
                  </span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">到料：</span>
                  <span class="text-orange-600">
                    {{ utils.formatter.number(getReceivedQtyInPurchaseUnit(row), {digits: 2}) }}
                    {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}
                  </span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="备注" prop="remark" show-overflow-tooltip class-name="rich-cell"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="80">
            <el-button :disabled="!MaterialTransferService.canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {Delete, Search, ShoppingCart, Switch, Undo} from "@icon-park/vue-next";
import {ref} from "vue";
import {useRouter} from "vue-router";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import AppDateRange from "@/framework/component/AppDateRange.vue";
import materialTransferApi from "@/application/api/materialTransferApi.ts";
import type { MaterialTransferDto } from "@/application/model/dto/MaterialTransferDto";
import type { MaterialTransferQuery } from "@/application/model/query/MaterialTransferQuery";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import CustomerCell from "@/application/view/support/cell/CustomerCell.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialPurchaseOrderCell from "@/application/view/support/cell/MaterialPurchaseOrderCell.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import utils from "@/framework/util/Utils.ts";
import MaterialTransferService from "@/application/service/MaterialTransferService.ts";
import Notifier from "@/framework/util/Notifier.ts";
import InventoryTransferOrderLink from "@/application/view/support/link/InventoryTransferOrderLink.vue";
import {SystemDefaults, SystemPages} from "@/application/common/const.ts";
import {putQuickActions} from "@/framework/util/QuickActions.ts";
import InventoryLocationType from "@/application/model/dict/InventoryLocationType.ts";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";

const transferGrid = useDataGrid<MaterialTransferDto>();
const transferGridParams = useDataGridParams<MaterialTransferQuery>({});
const current = ref<MaterialTransferDto>();
const router = useRouter();

const getReceivedQtyInPurchaseUnit = (row: MaterialTransferDto) => {
  if (!row.receivedQty || !row.material?.conversionRate || row.material.conversionRate <= 0) {
    return 0;
  }
  return row.receivedQty / row.material.conversionRate;
};

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
};

const queryTransfer = async (reset: boolean = false) => {
  try {
    reset && transferGridParams.reset();
    transferGrid.startLoading();
    const result = await materialTransferApi.query(transferGridParams.query, transferGrid.pagination);
    transferGrid.updatePage(result);
  } finally {
    transferGrid.finishLoading();
  }
};

const handleDelete = async (row: MaterialTransferDto) => {
  if (!row.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该调拨计划吗？');
    transferGrid.startLoading();
    await materialTransferApi.deleteTransfer(row.id);
    Notifier.messageSuccess('删除成功');
    await queryTransfer();
  } catch (error: any) {
    if (error.message !== '操作被取消') {
      Notifier.messageError(error.message || '删除失败');
    }
  } finally {
    transferGrid.finishLoading();
  }
};

const handleCreateTransfer = (row: MaterialTransferDto) => {

  const targetFactoryId = row.receiveFactoryId;
  // 获取调出工厂ID：优先使用 inventorySourceFactory，否则使用 originalFactory
  const sourceFactoryId = row.inventorySourceFactory?.id || row.originalFactory?.id;

  const quickActionData: any = {};
  if (targetFactoryId) {
    quickActionData.targetFactoryId = targetFactoryId;
  }
  if (sourceFactoryId) {
    quickActionData.sourceFactoryId = sourceFactoryId;
  }

  if (Object.keys(quickActionData).length > 0) {
    putQuickActions(SystemDefaults.QUICK_ACTION_CREATE_INVENTORY_TRANSFER_ORDER, quickActionData);
  }
  router.push({name: SystemPages.inventory_transfer_order});
};

queryTransfer();
</script>

