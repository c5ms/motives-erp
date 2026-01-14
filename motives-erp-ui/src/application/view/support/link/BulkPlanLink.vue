<template>
  <el-link type="primary" @click="handleOpenPlan">
    <slot>{{ display||no }}</slot>
  </el-link>
</template>

<script setup lang="ts">
import {useRouter} from "vue-router";
import {SystemPages} from "@/application/common/const.ts";

const props = defineProps<{
  id?: number;
  no?: string;
  display?: string;
}>()

const router = useRouter();

const handleOpenPlan = () => {
  if (props.id) {
    router.push({
      name: SystemPages.bulk_plan_mgr,
      query: {id: props.id}
    });
  }
};
</script>
