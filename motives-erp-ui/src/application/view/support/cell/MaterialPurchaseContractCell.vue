<template>
  <div :class="{ 'rich-cell-box': border }">
    <div class="font-semibold space-x-2">
      <purchase-contract-link :contract-id="props.contract?.id" :contract-no="props.contract?.no!" />
      <app-dict-render :dictionary="SysDictionary.MaterialPurchaseContractStatus" :value="props.contract?.status" />
      <el-button :icon="Edit" link @click="handleEditContract" />
    </div>
  </div>
</template>

<script lang="ts" setup>
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import PurchaseContractLink from '@/application/view/support/link/MaterialPurchaseContractLink.vue';
import { Edit } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import { SystemPages } from '@/application/common/SystemPages';
import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto.ts';

const router = useRouter();

const props = defineProps<{
  contract?: Partial<MaterialPurchaseContractDto>;
  border?: boolean;
}>();

const handleEditContract = () => {
  router.push({ name: SystemPages.purchase_contract_mgr, query: { id: props.contract?.id } });
};
</script>
