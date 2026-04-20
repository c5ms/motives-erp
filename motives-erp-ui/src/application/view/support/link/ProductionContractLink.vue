<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ contractNo || contractId }}</slot>
  </el-link>

  <app-window v-model="showDialog" height="90%" title="加工合同详情" width="1200px" @close="showDialog = false">
    <div v-if="contractDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="contractDetail.isReady && contractDetail.data" class="space-y-4 p-4">
      <div v-if="hasContractFile">
        <div class="border border-gray-200 rounded bg-gray-50 overflow-auto p-4">
          <app-html-render v-if="contractContent" :content="contractContent" container-class="overflow-auto" />
          <div v-else class="text-center py-8 text-gray-400">加载中...</div>
        </div>
      </div>
      <div v-else class="text-center py-8 text-gray-400 border border-gray-200 rounded">
        <el-empty description="当前尚未生成正式加工合同文件" />
      </div>
    </div>
    <div v-else-if="!contractDetail.isLoading" class="text-center py-8 text-gray-500">合同不存在</div>
  </app-window>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import productionContractApi from '@/application/api/productionContractApi.ts';
import sysFileApi from '@/application/api/sysFileApi.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import AppWindow from '@/framework/component/AppWindow.vue';
import AppHtmlRender from '@/framework/component/AppHtmlRender.vue';

const props = defineProps<{
  contractId?: number | null;
  contractNo?: string;
}>();

const showDialog = ref(false);
const contractDetail = useDataDetail<ProductionContractDto>();
const contractContent = ref<string>('');

const hasContractFile = computed(() => !!contractDetail.data?.contractFile?.id);

const loadContract = async () => {
  if (!props.contractId) {
    return;
  }
  try {
    contractDetail.startLoading();
    const contract = await productionContractApi.getById(props.contractId);
    contractDetail.load(contract);
    if (contract?.contractFile?.id) {
      try {
        contractContent.value = await sysFileApi.getContent(contract.contractFile.id);
      } catch (error) {
        console.error('加载合同文件内容失败:', error);
        contractContent.value = '';
      }
    } else {
      contractContent.value = '';
    }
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
