<template>
  <el-link type="primary" @click="handleOpenBulkTechnic">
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

const handleOpenBulkTechnic = () => {
  if (props.id) {
    router.push({
      name: SystemPages.bulk_technic_mgr,
      query: { id: props.id },
    });
  }
};
</script>
