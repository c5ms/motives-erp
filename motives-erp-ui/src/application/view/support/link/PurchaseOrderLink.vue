<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ contractNo || contractId }}</slot>
  </el-link>

  <app-window v-model="showDialog" height="80%" title="采购单详情" width="80%" @close="showDialog = false">
    <div v-if="contractDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="contractDetail.isReady && contractDetail.data" class="space-y-4 p-4">
      <purchase-order-read-only-view :order="contractDetail.data" />
    </div>
    <div v-else-if="!contractDetail.isLoading" class="text-center py-8 text-gray-500">采购单不存在</div>
  </app-window>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto.ts';
import purchaseOrderApi from '@/application/api/purchaseOrderApi.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import AppWindow from '@/framework/component/AppWindow.vue';
import PurchaseOrderReadOnlyView from '@/application/view/domain/approval/PurchaseOrderReadOnlyView.vue';

const props = defineProps<{
  contractId?: number | null;
  contractNo?: string;
}>();

const showDialog = ref(false);
const contractDetail = useDataDetail<PurchaseOrderDto>();

const loadContract = async () => {
  if (!props.contractId) {
    return;
  }
  try {
    contractDetail.startLoading();
    const contract = await purchaseOrderApi.getById(props.contractId);
    contractDetail.load(contract);
  } finally {
    contractDetail.finishLoading();
  }
};

watch(showDialog, newVal => {
  if (newVal) {
    loadContract();
  }
});
</script>