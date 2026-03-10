<template>
  <app-page>
    <app-grid-view :grid="inventoryGrid" pagination query-form-label-width="5em" show-query-form @query="queryInventory">

      <template #form>
        <app-grid-param label="库存类型">
          <app-dict-select v-model="inventoryGridParams.query.type" :dictionary="SysDictionary.InventoryType" clearable placeholder="全部"/>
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
        <app-grid-param label="款式">
          <style-select-v2 v-model="inventoryGridParams.query.styleId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="大货订单号">
          <el-input v-model.trim="inventoryGridParams.query.bulkOrderNo" clearable placeholder="请输入大货订单号"/>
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
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="House"/>
          <span>物料库存</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryInventory()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryInventory(true)">重置</el-button>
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
                  <span
                    class="cursor-pointer text-primary hover:underline"
                    :class="{ 'opacity-50 pointer-events-none': rowLockLoading[row.id] }"
                    @click="clickLock(row)"
                  >
                    {{ row.locked ? '已锁定' : '未锁定' }}
                  </span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">共享:</span>
                  <span
                    class="cursor-pointer text-primary hover:underline"
                    :class="{ 'opacity-50 pointer-events-none': rowSharedLoading[row.id] }"
                    @click="clickShared(row)"
                  >
                    {{ row.shared ? '共享' : '不共享' }}
                  </span>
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
          <el-table-column label="转换" v-slot="{row}" width="140" align="center">
            <div v-if="row.material?.conversionRate != null" class="flex items-center justify-center space-x-0.5 text-xs">
              <span class="text-gray-400">转换：</span>
              <span class="font-semibold text-amber-600">1</span>
              <span class="font-semibold text-amber-600">{{ bizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit!) }}</span>
              <span>=</span>
              <span>{{ row.material?.conversionRate }}</span>
              <span>{{ bizDictionary.MaterialUnit.findLabel(row.material?.baseUnit!) }}</span>
            </div>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="数量信息" v-slot="{row}" width="200">
            <div class="rich-cell-box">
              <div class="space-y-1 ">
                <div class="flex justify-between">
                  <span class="text-gray-500">总数量:</span>
                  <span class="text-orange-600 font-semibold">
                      {{ formatNumber(row.totalQty) }}
                      {{ row.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
                    </span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-500">可用数量:</span>
                  <span class="text-orange-600 font-semibold">
                      {{ formatNumber(row.availableQty) }}
                      {{ row.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
                    </span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-500">总量:</span>
                  <span>{{ formatNumber((row.totalQty || 0) * (row.material?.conversionRate ?? 1)) }}{{ row.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-500">可用:</span>
                  <span>{{ formatNumber((row.availableQty || 0) * (row.material?.conversionRate ?? 1)) }}{{ row.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}</span>
                </div>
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
import {reactive, ref} from "vue";
import {House, RefreshLeft, Search} from "@element-plus/icons-vue";
import Notifier from "@/framework/util/Notifier.ts";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import inventoryApi from "@/application/api/inventoryApi.ts";
import type {InventoryDto} from "@/application/model/dto/InventoryDto"
import type {InventoryQuery} from "@/application/model/query/InventoryQuery"
import AppIcon from "@/framework/component/AppIcon.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppTag from "@/framework/component/AppTag.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialPurchaseOrderCell from "@/application/view/support/cell/MaterialPurchaseOrderCell.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import MaterialSelectV2 from "@/application/view/support/select/MaterialSelectV2.vue";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import InventoryLocationType from "@/application/model/enums/InventoryLocationType.ts";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import InventoryDetail from "@/application/view/domain/inventory/InventoryDetail.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";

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

const rowLockLoading = reactive<Record<number, boolean>>({});
const rowSharedLoading = reactive<Record<number, boolean>>({});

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

const clickLock = async (row: InventoryDto) => {
  const nextLocked = !row.locked;
  const msg = row.locked ? '当前已锁定，确认取消锁定吗？' : '当前未锁定，确认锁定该库存吗？';
  try {
    await Notifier.messageConfirm(msg);
  } catch {
    return;
  }
  const id = row.id!;
  rowLockLoading[id] = true;
  try {
    const updated = await inventoryApi.setLocked(id, nextLocked);
    Object.assign(row, {locked: updated.locked});
    Notifier.messageSuccess(updated.locked ? '已锁定' : '已取消锁定');
  } catch (error) {
    Notifier.messageError((error as Error).message || '操作失败');
  } finally {
    rowLockLoading[id] = false;
  }
};

const clickShared = async (row: InventoryDto) => {
  const nextShared = !row.shared;
  const msg = row.shared ? '当前为共享状态，确认取消共享吗？' : '当前未共享，确认设为共享吗？';
  try {
    await Notifier.messageConfirm(msg);
  } catch {
    return;
  }
  const id = row.id!;
  rowSharedLoading[id] = true;
  try {
    const updated = await inventoryApi.setShared(id, nextShared);
    Object.assign(row, {shared: updated.shared});
    Notifier.messageSuccess(updated.shared ? '已设为共享' : '已取消共享');
  } catch (error) {
    Notifier.messageError((error as Error).message || '操作失败');
  } finally {
    rowSharedLoading[id] = false;
  }
};

queryInventory();
</script>

