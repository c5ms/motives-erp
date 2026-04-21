<template>
  <el-link type="primary" @click="handleOpen">
    <slot>{{ settlementNo || settlementId }}</slot>
  </el-link>
</template>

<script lang="ts" setup>
import { useRouter } from 'vue-router';
import { SystemPages } from '@/application/common/SystemPages';

const props = defineProps<{
  settlementId?: number | null;
  settlementNo?: string;
}>();

const router = useRouter();

const handleOpen = () => {
  if (props.settlementId) {
    router.push({
      name: SystemPages.material_purchase_settlement_mgr,
      query: { id: props.settlementId },
    });
  }
};
</script>
