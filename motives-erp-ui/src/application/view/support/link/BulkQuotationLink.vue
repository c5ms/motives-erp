<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ quotationNo || quotationId }}</slot>
  </el-link>

  <app-window v-model="showDialog" height="60%" title="报价单详情" width="800px" @close="showDialog = false">
    <div v-if="quotationDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="quotationDetail.isReady && quotationDetail.data" class="space-y-4 p-4">
      <quotation-read-only-view :quotation="quotationDetail.data" />
    </div>
    <div v-else-if="!quotationDetail.isLoading" class="text-center py-8 text-gray-500">报价单不存在</div>
  </app-window>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import type { BulkQuotationDto } from '@/application/model/dto/BulkQuotationDto';
import bulkQuotationApi from '@/application/api/bulkQuotationApi.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import AppWindow from '@/framework/component/AppWindow.vue';
import QuotationReadOnlyView from '@/application/view/domain/approval/QuotationReadOnlyView.vue';

const props = defineProps<{
  quotationId?: number | null;
  quotationNo?: string;
}>();

const showDialog = ref(false);
const quotationDetail = useDataDetail<BulkQuotationDto>();

const loadQuotation = async () => {
  if (!props.quotationId) {
    return;
  }
  try {
    quotationDetail.startLoading();
    const quotation = await bulkQuotationApi.getById(props.quotationId);
    quotationDetail.load(quotation);
  } finally {
    quotationDetail.finishLoading();
  }
};

watch(showDialog, newVal => {
  if (newVal) {
    loadQuotation();
  }
});
</script>