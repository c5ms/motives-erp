<template>
  <div :class="{ 'rich-cell-box': border }">
    <div class="font-semibold space-x-2 flex justify-between">
      <production-contract-link :contract-id="props.contract?.id" :contract-no="props.contract?.no!" />
      <div>
        <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="props.contract?.status" text />
        <el-button :icon="Edit" link @click="handleEditContract" />
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import ProductionContractLink from '@/application/view/support/link/ProductionContractLink.vue';
import { Edit } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import { SystemPages } from '@/application/common/SystemPages';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto.ts';

const router = useRouter();

const props = defineProps<{
  contract?: Partial<ProductionContractDto>;
  border?: boolean;
}>();

const handleEditContract = () => {
  router.push({ name: SystemPages.production_contract_mgr, query: { id: props.contract?.id } });
};
</script>
