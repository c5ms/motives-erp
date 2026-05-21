<template>
  <app-panel :icon="List" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>相关委托</span>
      （<span>{{ requests.length }} 个</span>）
    </template>
    <template #buttons>
      <el-button :disabled="acceptance?.status !== 'DRAFT'" :icon="Plus" type="primary" @click="showSelector = true">添加委托</el-button>
      <el-button :icon="Refresh" @click="loadRequests()">刷新</el-button>
    </template>

    <el-table :data="requests" border empty-text="暂无关联委托" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="出运委托号" prop="no" width="130" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" align="center" label="货物类型" prop="deliveryType" width="85" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.CustomsType)" align="center" label="报关模式" prop="customsType" width="85" />
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Port)" label="启运港" prop="portOfLoading" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Port)" label="目的港" prop="portOfDestination" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.Incoterms)" align="center" label="贸易条款" prop="incoterms" width="85" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" align="center" label="运输方式" prop="transportType" width="85" />
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Country)" label="启运国" prop="departureCountry" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Country)" label="目的国" prop="destinationCountry" width="90" />
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="报关如期" prop="customsDate" width="105" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="发票号" min-width="140" prop="invoiceNo" />
     <el-table-column align="center" fixed="right" label="操作" width="100">
        <template #default="{ row }">
          <el-button v-if="acceptance?.status === 'DRAFT'" :icon="Delete" size="small" type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showSelector" title="选择出运委托" width="1000px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="availableGrid.isLoading" @click="loadAvailable()">刷新</el-button>
      </div>
      <el-table :data="availableGrid.rows" border empty-text="暂无可添加的委托" row-key="id" show-overflow-tooltip @selection-change="(sel: ShipmentOrderDto[]) => availableGrid.select(sel)">
        <el-table-column align="center" type="selection" width="55" />
        <el-table-column label="出运委托号" prop="no" width="130" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" align="center" label="货物类型" prop="deliveryType" width="85" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.CustomsType)" align="center" label="报关模式" prop="customsType" width="75" />
        <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Port)" label="启运港" prop="portOfLoading" width="90" />
        <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Port)" label="目的港" prop="portOfDestination" width="90" />
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="船期" prop="shipDate" width="105" />
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="发票号" min-width="140" prop="invoiceNo" />
        <el-table-column align="right" label="总毛重" prop="totalGrossWeight" width="85" />
        <el-table-column align="right" label="总净重" prop="totalNetWeight" width="85" />
        <el-table-column align="right" label="总体积" prop="totalVolume" width="80" />
        <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总价值" prop="totalValue" width="95" />
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ availableGrid.selection.length }} 个</span>
          <div class="flex gap-2">
            <el-button @click="showSelector = false">取消</el-button>
            <el-button :disabled="availableGrid.selection.length === 0" type="primary" @click="handleConfirmAdd">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Delete, List, Plus, Refresh } from '@element-plus/icons-vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppPanel from '@/framework/component/AppPanel.vue';
import type { CustomsAcceptanceDto } from '@/application/model/dto/CustomsAcceptanceDto';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import customsAcceptanceApi from '@/application/api/customsAcceptanceApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';

const props = defineProps<{
  acceptance: CustomsAcceptanceDto;
}>();

const emits = defineEmits<{ (e: 'requests-changed'): void }>();

const loading = useLoading();
const showSelector = ref(false);
const availableGrid = useDataGrid<ShipmentOrderDto>();
const requests = ref<ShipmentOrderDto[]>([]);

const loadRequests = async () => {
  if (!props.acceptance?.id) return;
  loading.startLoading();
  try {
    requests.value = await customsAcceptanceApi.listBoundShipmentOrders(props.acceptance.id);
  } finally {
    loading.finishLoading();
  }
};

const loadAvailable = async () => {
  if (!props.acceptance?.id) return;
  availableGrid.startLoading();
  try {
    const result = await customsAcceptanceApi.listAvailableShipmentOrders(props.acceptance.id);
    availableGrid.updateRows(result);
  } finally {
    availableGrid.finishLoading();
  }
};

const handleConfirmAdd = async () => {
  if (availableGrid.selection.length === 0) return;
  
  try {
    const ids = availableGrid.selection.map(r => r.id!);
    await customsAcceptanceApi.addShipmentOrders(props.acceptance.id!, ids);
    Notifier.messageSuccess('添加成功');
    showSelector.value = false;
    emits('requests-changed');
    await loadRequests();
  } catch (error) {
    Notifier.messageError('添加失败');
  }
};

const handleRemove = async (row: ShipmentOrderDto) => {
  await Notifier.messageConfirm('确认移除该委托？');

  try {
    await customsAcceptanceApi.removeShipmentOrder(props.acceptance.id!, row.id!);
    Notifier.messageSuccess('移除成功');
    emits('requests-changed');
    await loadRequests();
  } catch (error) {
    Notifier.messageError('移除失败');
  }
};

watch(() => props.acceptance?.id, () => {
  loadRequests();
});

watch(showSelector, (val) => {
  if (val) {
    loadAvailable();
  } else {
    availableGrid.clear();
  }
});

loadRequests();
</script>
