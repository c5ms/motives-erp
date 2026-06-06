<template>
  <app-panel :icon="List" title="">
    <template #title>
      <span>相关订单</span>
      （
      <span>{{ orders?.length ?? 0 }}个</span>
      ）
    </template>
    <template #buttons>
      <el-button :disabled="BulkPlanService.isClosed(props.plan)" :icon="Plus" type="primary" @click="showOrderSelector = true">添加订单</el-button>
      <el-button :icon="Refresh" type="primary" @click="loadOrders()">刷新</el-button>
    </template>

    <el-table :data="orders" border empty-text="暂无相关订单" row-key="id" show-overflow-tooltip>
      <el-table-column label="ID" prop="id" width="60" />
      <el-table-column v-slot="{ row }" label="订单编号" prop="no" width="130">
        <bulk-order-link v-if="row.no" :no="row.no" />
        <span v-else class="text-gray-400">待生成</span>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="客户订单号" prop="po" width="130">
        <span>{{ row.po + '' + (row.poItem ? '-' + row.poItem : '') }}</span>
      </el-table-column>
      <el-table-column v-slot="{ row }" align="right" label="单价" prop="unitPrice" width="80">
        <span v-if="row.unitPrice">{{ Utils.formatter.money(row.unitPrice, { currency: row.currency }) }}</span>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number()" align="right" label="件数" prop="totalOrderQuantity" width="60" />
      <el-table-column label="颜色" prop="color" width="90" />
      <el-table-column label="接单工厂" width="120">
        <template #default="{ row }">
          <span v-if="row.takingFactory?.shortName">{{ row.takingFactory.shortName }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="生产工厂" width="120">
        <template #default="{ row }">
          <span v-if="row.productionFactory?.shortName">{{ row.productionFactory.shortName }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" align="center" label="交期" prop="deliveryDate" width="100" />
      <el-table-column label="备注" min-width="200" prop="remark" />
      <el-table-column align="center" fixed="right" label="操作" width="100">
        <template #default="{ row }">
          <el-button :disabled="BulkPlanService.isClosed(props.plan)" :icon="Delete" type="danger" @click="handleUnbindOrder(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="showOrderSelector" :close-on-click-modal="false" :close-on-press-escape="false" title="选择订单" width="1200px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="orderGrid.isLoading" type="primary" @click="loadUnboundOrdersForSelector">刷新</el-button>
      </div>
      <el-table ref="bulkOrderTable" :data="orderGrid.rows" border empty-text="暂无可绑定的订单" row-key="id" show-overflow-tooltip @selection-change="(selection: BulkOrderDto[]) => orderGrid.select(selection)" @row-click="handleRowClick">
        <el-table-column align="center" type="selection" width="55" />
        <el-table-column v-slot="{ row }" label="订单编号" prop="no" width="140">
          <bulk-order-link v-if="row.no" :no="row.no" />
        </el-table-column>
        <el-table-column v-slot="{ row }" label="客户订单号" width="130">
          <span>{{ row.po + '' + (row.poItem ? '-' + row.poItem : '') }}</span>
        </el-table-column>
        <el-table-column label="大货款号" prop="style.bulkStyleNo" width="100" />
        <el-table-column label="颜色" prop="color" />
        <el-table-column label="接单工厂" width="120">
          <template #default="{ row }">
            <span v-if="row.takingFactory?.shortName">{{ row.takingFactory.shortName }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="生产工厂" width="120">
          <template #default="{ row }">
            <span v-if="row.productionFactory?.shortName">{{ row.productionFactory.shortName }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column :formatter="appGridFormatter.number()" align="right" label="件数" prop="totalOrderQuantity" width="60" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.BulkOrderStatus)" label="状态" prop="status" width="80" />
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="来单日期" prop="orderDate" width="100" />
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="交货日期" prop="deliveryDate" width="100" />
        <el-table-column v-slot="{ row }" align="right" label="单价" prop="unitPrice" width="100">
          <span v-if="row.unitPrice">{{ Utils.formatter.money(row.unitPrice, { currency: row.currency }) }}</span>
        </el-table-column>
        <el-table-column label="备注" prop="remark" />
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ orderGrid.selection.length }} 个订单</span>
          <div class="flex gap-2">
            <el-button @click="showOrderSelector = false">取消</el-button>
            <el-button :disabled="orderGrid.selection.length === 0" type="primary" @click="handleConfirmSelect">确定 ({{ orderGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef, watch } from 'vue';
import { Delete, List, Plus, Refresh } from '@element-plus/icons-vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppPanel from '@/framework/component/AppPanel.vue';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto';
import type { BulkBomDto } from '@/application/model/dto/BulkBomDto';
import bulkBomApi from '@/application/api/bulkBomApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import Utils from '@/framework/util/Utils.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import type { TableInstance } from 'element-plus';
import { get } from '@vueuse/core';
import BulkPlanService from '@/application/service/BulkBomService.ts';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';

const props = defineProps<{
  plan: BulkBomDto;
}>();

const emits = defineEmits(['orders-changed']);

const showOrderSelector = ref(false);
const loading = useLoading();
const bulkOrderTable = useTemplateRef<TableInstance>('bulkOrderTable');
const orderGrid = useDataGrid<BulkOrderDto>();
let orders = ref<Array<BulkOrderDto>>();

const loadOrders = async () => {
  try {
    // loading.startLoading()
    orders.value = await bulkBomApi.listBoundOrders(props.plan.id!);
  } finally {
    // loading.finishLoading()
  }
};

const loadUnboundOrdersForSelector = async () => {
  try {
    orderGrid.startLoading();
    const rows = await bulkBomApi.listAvailableOrders(props.plan.id!);
    orderGrid.updateRows(rows);
  } catch (error) {
    console.error('加载订单失败:', error);
  } finally {
    orderGrid.finishLoading();
  }
};

const handleRowClick = (row: BulkOrderDto) => {
  get(bulkOrderTable)?.toggleRowSelection(row);
};

const handleConfirmSelect = async () => {
  const selectedOrders = orderGrid.selection;
  if (selectedOrders.length === 0) {
    Notifier.messageWarning('请选择要绑定的订单');
    return;
  }

  try {
    await bulkBomApi.addOrders(
      props.plan.id!,
      selectedOrders.map(order => order.id!),
    );
    Notifier.messageSuccess('绑定成功');
    showOrderSelector.value = false;
    await loadOrders();
    emits('orders-changed');
  } catch (error) {
    console.error('绑定订单失败:', error);
    Notifier.messageError('绑定订单失败');
  }
};

watch(showOrderSelector, newVal => {
  if (newVal) {
    loadUnboundOrdersForSelector();
  } else {
    orderGrid.clear();
  }
});

const handleUnbindOrder = async (order: BulkOrderDto) => {
  await Notifier.messageConfirm(`确定要移除订单 ${order.no} 的绑定关系吗？`);
  await bulkBomApi.removeOrders(props.plan.id!, [order.id!]);
  Notifier.messageSuccess('移除成功');
  await loadOrders();
  emits('orders-changed');
};

loadOrders();
</script>
