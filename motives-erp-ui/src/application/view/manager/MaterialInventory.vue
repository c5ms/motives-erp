<template>
  <app-page>
    <app-grid-view :grid="inventoryGrid" pagination query-form-label-width="5em" show-query-form @query="queryInventory">

      <template #form>
        <app-grid-params-field label="库存类型">
          <app-dict-select v-model="inventoryGridParams.query.type" :dictionary="SysDictionary.InventoryType" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="库存状态">
          <app-dict-select v-model="inventoryGridParams.query.status" :dictionary="SysDictionary.InventoryStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="库存来源">
          <app-dict-select v-model="inventoryGridParams.query.source" :dictionary="SysDictionary.InventorySource" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="物料">
          <material-select v-model="inventoryGridParams.query.materialId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="供应商">
          <supplier-select v-model="inventoryGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="工厂">
          <factory-select v-model="inventoryGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="是否锁定">
          <el-select v-model="inventoryGridParams.query.locked" clearable placeholder="全部">
            <el-option :value="true" label="是"/>
            <el-option :value="false" label="否"/>
          </el-select>
        </app-grid-params-field>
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
        <el-table height="100%" highlight-current-row :data="inventoryGrid.rows" border row-key="id">
          <el-table-column align="center" label="ID" prop="id" width="60"/>
          <el-table-column label="库存类型" width="100" v-slot="{row}">
            <app-dict-render :dictionary="SysDictionary.InventoryType" :value="row.type"/>
          </el-table-column>
          <el-table-column label="库存状态" width="100" v-slot="{row}">
            <app-dict-render :dictionary="SysDictionary.InventoryStatus" :value="row.status"/>
          </el-table-column>
          <el-table-column label="库存来源" width="100" v-slot="{row}">
            <app-dict-render :dictionary="SysDictionary.InventorySource" :value="row.source"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="物料" min-width="200">
            <material-cell v-if="row.material" :material="row.material" show-all/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="供应商" min-width="150">
            <supplier-cell v-if="row.supplier" :supplier="row.supplier"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="位置" min-width="150">
            <div class="space-y-1">
              <div v-if="row.locationType === 'FACTORY' && row.factory">
                <span class="text-gray-500">工厂:</span>
                <factory-cell :factory="row.factory"/>
              </div>
              <div v-if="row.locationType === 'SUPPLIER' && row.locationSupplier">
                <span class="text-gray-500">供应商:</span>
                <supplier-cell :supplier="row.locationSupplier"/>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="数量信息" width="200" v-slot="{row}">
            <div class="space-y-1 text-sm">
              <div class="flex justify-between">
                <span class="text-gray-500">总数量:</span>
                <span>{{ row.totalQty }}</span>
              </div>
              <div class="flex justify-between">
                <span class="text-gray-500">可用数量:</span>
                <span>{{ row.availableQty }}</span>
              </div>
              <div class="flex justify-between">
                <span class="text-gray-500">锁定数量:</span>
                <span>{{ row.lockedQty }}</span>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="单价" prop="unitPrice" width="100" align="right">
            <template #default="{row}">
              {{ formatMoney(row.unitPrice) }}
            </template>
          </el-table-column>
          <el-table-column label="总价值" prop="totalValue" width="120" align="right">
            <template #default="{row}">
              {{ formatMoney(row.totalValue) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="120" v-slot="{row}">
            <div class="space-y-1">
              <app-tag v-if="row.locked" type="warning">已锁定</app-tag>
              <app-tag v-else type="warning" >未锁定</app-tag>
              <app-tag v-if="row.shared" type="success">共享</app-tag>
              <app-tag v-else type="success" >不共享</app-tag>
              <app-tag v-if="row.empty" type="info">空</app-tag>
            </div>
          </el-table-column>
          <el-table-column label="入库时间" prop="stockInTime" width="150">
            <template #default="{row}">
              {{ row.stockInTime ? utils.formatter.date(row.stockInTime, SystemFormats.datetime) : '' }}
            </template>
          </el-table-column>
          <el-table-column label="出库时间" prop="stockOutTime" width="150">
            <template #default="{row}">
              {{ row.stockOutTime ? utils.formatter.date(row.stockOutTime, SystemFormats.datetime) : '' }}
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {Search, Undo, Warehousing} from "@icon-park/vue-next";
import Notifier from "@/framework/util/Notifier.ts";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import inventoryApi from "@/application/api/inventoryApi.ts";
import type InventoryDto from "@/application/model/dto/InventoryDto.ts";
import type InventoryQuery from "@/application/model/query/InventoryQuery.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppTag from "@/framework/component/AppTag.vue";
import MaterialSelect from "@/application/view/support/select/MaterialSelect.vue";
import SupplierSelect from "@/application/view/support/select/SupplierSelect.vue";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";

const inventoryGrid = useDataGrid<InventoryDto>();
const inventoryGridParams = useDataGridParams<InventoryQuery>({});

const formatMoney = (amount?: number | null) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, {currency: 'CNY', digits: 2});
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

