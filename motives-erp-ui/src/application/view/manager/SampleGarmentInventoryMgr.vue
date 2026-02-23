<template>
  <app-page>
    <app-grid-view :grid="inventoryGrid" pagination query-form-label-width="5em" show-query-form @query="queryInventory">

      <template #form>
        <app-grid-param label="库存状态">
          <app-dict-select v-model="inventoryGridParams.query.status" :dictionary="SysDictionary.InventoryStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="库存来源">
          <app-dict-select v-model="inventoryGridParams.query.source" :dictionary="SysDictionary.InventorySource" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款号">
          <el-input v-model.trim="inventoryGridParams.query.styleNo" clearable placeholder="包含"/>
        </app-grid-param>
        <app-grid-param label="是否为空">
          <el-select v-model="inventoryGridParams.query.empty" clearable placeholder="全部">
            <el-option :value="false" label="否"/>
            <el-option :value="true" label="是"/>
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="Warehousing"/>
          <span>样衣库存</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryInventory()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryInventory(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" :data="inventoryGrid.rows" border row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="库存状态" v-slot="{row}" width="100">
            <app-dict-render :dictionary="SysDictionary.InventoryStatus" :value="row.status"/>
          </el-table-column>
          <el-table-column label="库存来源" v-slot="{row}" width="110">
            <app-dict-render :dictionary="SysDictionary.InventorySource" :value="row.source"/>
          </el-table-column>
          <el-table-column label="库存类型" v-slot="{row}" width="100">
            <app-dict-render :dictionary="SysDictionary.InventoryUnitType" :value="row.type"/>
          </el-table-column>
          <el-table-column label="款号" prop="styleNo" width="120" show-overflow-tooltip/>
          <el-table-column label="颜色" prop="color" width="80"/>
          <el-table-column label="尺码" prop="size" width="70"/>
          <el-table-column label="客户" prop="customerShortName" width="100" show-overflow-tooltip/>
          <el-table-column label="打样单号" prop="sampleOrder.no" width="120" show-overflow-tooltip/>
          <el-table-column label="打样单状态" v-slot="{row}" width="100">
            <app-dict-render :dictionary="SysDictionary.SampleOrderStatus" :value="row.sampleOrder?.status"/>
          </el-table-column>
          <el-table-column label="打样单类型" v-slot="{row}" width="100">
            <app-dict-render :dictionary="SysDictionary.SampleOrderType" :value="row.sampleOrder?.type"/>
          </el-table-column>
          <el-table-column label="打样单结果" v-slot="{row}" width="100">
            <app-dict-render :dictionary="SysDictionary.SampleOrderResult" :value="row.sampleOrder?.result"/>
          </el-table-column>
          <el-table-column label="客户" prop="sampleOrder.customer.shortName" width="120" show-overflow-tooltip/>
          <el-table-column label="款式" prop="sampleOrder.style.styleName" width="150" show-overflow-tooltip/>
          <el-table-column label="总数量" prop="totalQty" width="90" align="right"/>
          <el-table-column label="可用数量" prop="availableQty" width="90" align="right"/>
          <el-table-column label="锁定数量" prop="lockedQty" width="90" align="right"/>
          <el-table-column label="单价" prop="unitPrice" width="90" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.unitPrice, {currency: 'CNY'}) }}</span>
          </el-table-column>
          <el-table-column label="总价值" prop="totalValue" width="90" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.totalValue, {currency: 'CNY'}) }}</span>
          </el-table-column>
          <el-table-column label="工厂" prop="factory.name" width="120" show-overflow-tooltip/>
          <el-table-column label="供应商" prop="supplier.name" width="120" show-overflow-tooltip/>
          <el-table-column label="入库时间" prop="stockInTime" width="150">
            <template #default="{row}">
              {{ row.stockInTime ? utils.formatter.date(row.stockInTime, SystemFormats.datetime) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="出库时间" prop="stockOutTime" width="150">
            <template #default="{row}">
              {{ row.stockOutTime ? utils.formatter.date(row.stockOutTime, SystemFormats.datetime) : '-' }}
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
import AppGridParam from "@/framework/component/AppGridParam.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import inventoryApi from "@/application/api/inventoryApi.ts";
import type { InventoryDto } from "@/application/model/dto/InventoryDto"
import type { InventoryQuery } from "@/application/model/query/InventoryQuery"
import AppIcon from "@/framework/component/AppIcon.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";

const inventoryGrid = useDataGrid<InventoryDto>();
const inventoryGridParams = useDataGridParams<InventoryQuery>({});

const queryInventory = async (reset = false) => {
  try {
    reset && inventoryGridParams.reset();
    inventoryGrid.startLoading();
    const result = await inventoryApi.querySampleGarment(inventoryGridParams.query, inventoryGrid.pagination);
    inventoryGrid.updatePage(result);
  } catch (error) {
    Notifier.messageError((error as Error).message || "查询失败");
  } finally {
    inventoryGrid.finishLoading();
  }
};

queryInventory();
</script>
