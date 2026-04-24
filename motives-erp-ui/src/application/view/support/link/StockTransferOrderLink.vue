<template>
  <el-link type="primary" underline="always" @click="handleClick">
    <slot>{{ no || `#${id}` }}</slot>
  </el-link>
</template>

<script lang="ts" setup>
import { useRouter } from 'vue-router';
import { SystemPages } from '@/application/common/SystemPages';

const props = defineProps<{
  id: number;
  no?: string;
}>();

const router = useRouter();

const handleClick = () => {
  router.push({ name: SystemPages.stock_transfer_order_mgr, query: { id: props.id } });
};
</script>
