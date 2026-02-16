<template>
  <app-page>
    <app-grid-view :grid="inventoryGrid" pagination query-form-label-width="5em" show-query-form @query="queryInventory">

      <template #form>
        <app-grid-param label="款号">
          <el-input v-model.trim="inventoryGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-param>
        <app-grid-param label="库存类型">
          <app-dict-select v-model="inventoryGridParams.query.type" :dictionary="SysDictionary.InventoryType" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="库存状态">
          <app-dict-select v-model="inventoryGridParams.query.status" :dictionary="SysDictionary.InventoryStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="库存来源">
          <app-dict-select v-model="inventoryGridParams.query.source" :dictionary="SysDictionary.InventorySource" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="物料">
          <material-select-v2 v-model="inventoryGridParams.query.materialId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="inventoryGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="工厂">
          <factory-select-v2 v-model="inventoryGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="库存状态">
          <app-dict-select v-model="inventoryGridParams.query.status" :dictionary="SysDictionary.InventoryStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="是否锁定">
          <el-select v-model="inventoryGridParams.query.locked" clearable placeholder="全部">
            <el-option :value="true" label="是"/>
            <el-option :value="false" label="否"/>
          </el-select>
        </app-grid-param>
        <app-grid-param label="库存来源">
          <app-dict-select v-model="inventoryGridParams.query.source" :dictionary="SysDictionary.InventorySource" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="Warehousing"/>
          <span>物料库存</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryInventory()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryInventory(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="inventoryGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="库存信息" v-slot="{row}" width="300">
            <div class="rich-cell-box">
              <div class="space-y-1 text-xs grid grid-cols-3">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">状态:</span>
                  <app-dict-render :dictionary="SysDictionary.InventoryStatus" :value="row.status"/>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">类型:</span>
                  <app-dict-render :dictionary="SysDictionary.InventoryType" :value="row.type"/>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">来源:</span>
                  <app-dict-render :dictionary="SysDictionary.InventorySource" :value="row.source"/>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">锁定:</span>
                  <app-tag v-if="row.locked" type="warning">已锁定</app-tag>
                  <app-tag v-else type="warning">未锁定</app-tag>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">共享:</span>
                  <app-tag v-if="row.shared" type="success">共享</app-tag>
                  <app-tag v-else type="warning">不共享</app-tag>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">出清:</span>
                  <app-tag v-if="row.empty" type="warning">已出清</app-tag>
                  <app-tag v-if="!row.empty" type="success">未出清</app-tag>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="物料" v-slot="{row}" min-width="280">
            <material-cell v-if="row.material" :material="row.material" :columns="2" show-main border/>
          </el-table-column>
          <el-table-column label="供应商" v-slot="{row}" min-width="150">
            <supplier-cell v-if="row.supplier" :supplier="row.supplier" border/>
          </el-table-column>
          <el-table-column label="位置" v-slot="{row}" min-width="150">
            <div v-if="row.locationType === InventoryLocationType.FACTORY.name && row.factory">
              <factory-cell :factory="row.factory" show-biz-type border/>
            </div>
          </el-table-column>
          <el-table-column label="业务" v-slot="{row}" min-width="200">
            <div class="space-y-1">
              <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border/>
              <material-purchase-order-cell v-if="row.purchaseOrder" :order="row.purchaseOrder" border/>
            </div>
          </el-table-column>
          <el-table-column label="数量信息" v-slot="{row}" width="200">
            <div class="rich-cell-box">
              <div class="space-y-1 ">

                <template v-if="row.material?.conversionRate && row.material.conversionRate >1">
                  <div class="flex justify-between pt-1 border-t border-gray-200">
                    <span class="text-gray-500">总数量:</span>
                    <span class="text-orange-600 font-semibold">
                      {{ formatNumber((row.totalQty || 0) / row.material.conversionRate) }}
                      {{ row.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
                    </span>
                  </div>
                  <div class="flex justify-between">
                    <span class="text-gray-500">可用数量:</span>
                    <span class="text-orange-600 font-semibold">
                      {{ formatNumber((row.availableQty || 0) / row.material.conversionRate) }}
                      {{ row.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
                    </span>
                  </div>
                </template>
                <template v-else>
                  <div class="flex justify-between">
                    <span class="text-gray-500">总量:</span>
                    <span>{{ formatNumber(row.totalQty) }}{{ row.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}</span>
                  </div>
                  <div class="flex justify-between">
                    <span class="text-gray-500">可用:</span>
                    <span>{{ formatNumber(row.availableQty) }}{{ row.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}</span>
                  </div>
                </template>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="价值信息" v-slot="{row}" width="150">
            <div class="rich-cell-box">
              <div class="space-y-1 ">
                <div class="flex justify-between">
                  <span class="text-gray-500">单价:</span>
                  <span class="text-right">{{ formatMoney(row.unitPrice) }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-500">总值:</span>
                  <span class="text-right">{{ formatMoney(row.totalValue) }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="出库入时间" v-slot="{row}" width="180">
            <div class="rich-cell-box">
              <div class="space-y-1">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">入库:</span>
                  <span>{{ row.stockInTime ? utils.formatter.date(row.stockInTime, SystemFormats.datetime) : '-' }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">出库:</span>
                  <span>{{ row.stockOutTime ? utils.formatter.date(row.stockOutTime, SystemFormats.datetime) : '-' }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="操作" width="100" align="center" fixed="right">
            <template #default="{row}">
              <el-button type="primary" link @click="openDetail(row)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <inventory-detail v-model="showDetail" :inventory-id="selectedInventoryId"/>
  </app-page>
</template>

<script lang="ts" setup>
import {ref} from "vue";
import {Search, Undo, Warehousing} from "@icon-park/vue-next";
import Notifier from "@/framework/util/Notifier.ts";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import inventoryApi from "@/application/api/inventoryApi.ts";
import type InventoryDto from "@/application/model/dto/InventoryDto.ts";
import type InventoryQuery from "@/application/model/query/InventoryQuery.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppTag from "@/framework/component/AppTag.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialPurchaseOrderCell from "@/application/view/support/cell/MaterialPurchaseOrderCell.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import MaterialSelectV2 from "@/application/view/support/select/MaterialSelectV2.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import InventoryLocationType from "@/application/model/enums/InventoryLocationType.ts";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import InventoryDetail from "@/application/view/domain/inventory/InventoryDetail.vue";

const inventoryGrid = useDataGrid<InventoryDto>();
const showDetail = ref(false);
const selectedInventoryId = ref<number | undefined>();

const openDetail = (row: InventoryDto) => {
  selectedInventoryId.value = row.id;
  showDetail.value = true;
};
const inventoryGridParams = useDataGridParams<InventoryQuery>({
  status: 'NORMAL',
  locked: false
});

const formatMoney = (amount?: number | null) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, {currency: 'CNY', digits: 2});
};

const formatNumber = (value?: number | null) => {
  if (value == null) {
    return "-";
  }
  return utils.formatter.number(value, {digits: 2});
};

const queryInventory = async (reset: boolean = false) => {
  try {
    reset && inventoryGridParams.reset();
    inventoryGrid.startLoading();
    const result = await inventoryApi.queryMaterial(inventoryGridParams.query, inventoryGrid.pagination);
    inventoryGrid.updatePage(result);
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败');
  } finally {
    inventoryGrid.finishLoading();
  }
};

queryInventory();
</script>

