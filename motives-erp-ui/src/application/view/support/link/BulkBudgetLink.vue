<template>
  <el-link type="primary" @click="handleOpenBudget">
    <slot>{{ display || no }}</slot>
  </el-link>
</template>

<script lang="ts" setup>
import { useRouter } from 'vue-router';
import { SystemPages } from '@/application/common/SystemPages';

const props = defineProps<{
  id?: number;
  no?: string;
  display?: string;
}>();

const router = useRouter();

const handleOpenBudget = () => {
  if (props.id) {
    router.push({
      name: SystemPages.bulk_budget_mgr,
      query: { id: props.id },
    });
  }
};
</script>
