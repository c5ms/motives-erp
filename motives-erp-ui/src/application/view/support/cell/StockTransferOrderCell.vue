<template>
  <div :class="{ 'rich-cell-box': border }">
    <div class="font-semibold space-x-2">
      <stock-transfer-order-link :id="props.order?.id!" :no="props.order?.no!" />
      <app-dict-render :dictionary="SysDictionary.StockTransferOrderStatus" :value="props.order?.status" />
      <el-button :icon="Edit" link @click="handleEditOrder" />
    </div>
  </div>
</template>

<script lang="ts" setup>
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import StockTransferOrderLink from '@/application/view/support/link/StockTransferOrderLink.vue';
import { Edit } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import { SystemPages } from '@/application/common/SystemPages';
import type { StockTransferOrderDto } from '@/application/model/dto/StockTransferOrderDto.ts';

const router = useRouter();

const props = defineProps<{
  order?: Partial<StockTransferOrderDto>;
  border?: boolean;
}>();

const handleEditOrder = () => {
  router.push({ name: SystemPages.stock_transfer_order_mgr, query: { id: props.order?.id } });
};
</script>