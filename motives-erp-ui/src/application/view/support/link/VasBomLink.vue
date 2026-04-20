<template>
  <el-link type="primary" @click="handleOpenVasBom">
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

const handleOpenVasBom = () => {
  if (props.id) {
    router.push({
      name: SystemPages.vas_bom_mgr,
      query: { id: props.id },
    });
  }
};
</script>
