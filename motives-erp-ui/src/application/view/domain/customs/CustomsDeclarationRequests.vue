<template>
  <app-panel :icon="List" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>相关委托</span>
      （<span>{{ requests.length }} 个</span>）
    </template>
    <template #buttons>
      <el-button :disabled="declaration?.status !== 'DRAFT'" :icon="Plus" type="primary" @click="showSelector = true">添加委托</el-button>
      <el-button :icon="Refresh" @click="loadRequests()">刷新</el-button>
    </template>

    <el-table :data="requests" border empty-text="暂无关联委托" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="出运委托号" prop="no" width="130" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" align="center" label="货物类型" prop="deliveryType" width="85" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.DeliveryTradeMode)" align="center" label="报关模式" prop="tradeMode" width="75" />
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Port)" label="启运港" prop="portOfLoading" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Port)" label="目的港" prop="portOfDestination" width="90" />
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="船期" prop="shipDate" width="105" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="发票号" min-width="140" prop="invoiceNo" />
      <el-table-column align="right" label="总毛重" prop="totalGrossWeight" width="85" />
      <el-table-column align="right" label="总净重" prop="totalNetWeight" width="85" />
      <el-table-column align="right" label="总体积" prop="totalVolume" width="80" />
      <el-table-column align="right" label="总价值" prop="totalValue" width="95" :formatter="appGridFormatter.number(2)" />
      <el-table-column align="right" label="总纸箱" prop="totalCarton" width="75" />
      <el-table-column label="备注" min-width="90" prop="remark" show-overflow-tooltip />
      <el-table-column align="center" label="物流状态" prop="deliveryStatus" width="85" :formatter="appGridFormatter.dict(SysDictionary.CompleteStatus)" />
      <el-table-column align="center" label="报关状态" prop="customsStatus" width="85" :formatter="appGridFormatter.dict(SysDictionary.CompleteStatus)" />
      <el-table-column align="center" fixed="right" label="操作" width="100">
        <template #default="{ row }">
          <el-button v-if="declaration?.status === 'DRAFT'" :icon="Delete" size="small" type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showSelector" title="选择出运委托" width="1000px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="availableGrid.isLoading" @click="loadAvailable()">刷新</el-button>
      </div>
      <el-table :data="availableGrid.rows" border empty-text="暂无可添加的委托" row-key="id" show-overflow-tooltip @selection-change="(sel: DeliveryRequestDto[]) => availableGrid.select(sel)">
        <el-table-column align="center" type="selection" width="55" />
        <el-table-column label="出运委托号" prop="no" width="130" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" align="center" label="货物类型" prop="deliveryType" width="85" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.DeliveryTradeMode)" align="center" label="报关模式" prop="tradeMode" width="75" />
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
import type { CustomsDeclarationDto } from '@/application/model/dto/CustomsDeclarationDto';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import customsDeclarationApi from '@/application/api/customsDeclarationApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';

const props = defineProps<{
  declaration: CustomsDeclarationDto;
}>();

const emits = defineEmits<{ (e: 'requests-changed'): void }>();

const loading = useLoading();
const showSelector = ref(false);
const availableGrid = useDataGrid<DeliveryRequestDto>();
const requests = ref<DeliveryRequestDto[]>([]);

const loadRequests = async () => {
  if (!props.declaration?.id) return;
  loading.startLoading();
  try {
    requests.value = await customsDeclarationApi.listBoundDeliveryRequests(props.declaration.id);
  } finally {
    loading.finishLoading();
  }
};

const loadAvailable = async () => {
  if (!props.declaration?.id) return;
  availableGrid.startLoading();
  try {
    const result = await customsDeclarationApi.listAvailableDeliveryRequests(props.declaration.id);
    availableGrid.updateRows(result);
  } finally {
    availableGrid.finishLoading();
  }
};

const handleConfirmAdd = async () => {
  if (availableGrid.selection.length === 0) return;
  
  try {
    const ids = availableGrid.selection.map(r => r.id!);
    await customsDeclarationApi.addDeliveryRequests(props.declaration.id!, ids);
    Notifier.messageSuccess('添加成功');
    showSelector.value = false;
    emits('requests-changed');
    await loadRequests();
  } catch (error) {
    Notifier.messageError('添加失败');
  }
};

const handleRemove = async (row: DeliveryRequestDto) => {
  await Notifier.messageConfirm('确认移除该委托？');

  try {
    await customsDeclarationApi.removeDeliveryRequest(props.declaration.id!, row.id!);
    Notifier.messageSuccess('移除成功');
    emits('requests-changed');
    await loadRequests();
  } catch (error) {
    Notifier.messageError('移除失败');
  }
};

watch(() => props.declaration?.id, () => {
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
