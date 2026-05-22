<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ contractNo || contractId }}</slot>
  </el-link>

  <app-window v-model="showDialog" height="90%" title="加工合同详情" width="1200px" @close="showDialog = false">
    <div v-if="contractDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="contractDetail.isReady && contractDetail.data" class="space-y-4 p-4">
      <production-contract-read-only-view :contract="contractDetail.data" />
    </div>
    <div v-else-if="!contractDetail.isLoading" class="text-center py-8 text-gray-500">合同不存在</div>
  </app-window>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import productionContractApi from '@/application/api/productionContractApi.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import AppWindow from '@/framework/component/AppWindow.vue';
import ProductionContractReadOnlyView from '@/application/view/domain/approval/ProductionContractReadOnlyView.vue';

const props = defineProps<{
  contractId?: number | null;
  contractNo?: string;
}>();

const showDialog = ref(false);
const contractDetail = useDataDetail<ProductionContractDto>();

const loadContract = async () => {
  if (!props.contractId) {
    return;
  }
  try {
    contractDetail.startLoading();
    const contract = await productionContractApi.getById(props.contractId);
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