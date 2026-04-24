<template>
  <el-link type="primary" @click="handleOpenPlan">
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

const handleOpenPlan = () => {
  if (props.id) {
    router.push({
      name: SystemPages.bulk_plan_mgr,
      query: { id: props.id },
    });
  }
};
</script>
