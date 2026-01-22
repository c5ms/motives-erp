<template>
  <el-link type="primary" @click="handleOpenTechnicManual">
    <slot>{{ display || no }}</slot>
  </el-link>
</template>

<script lang="ts" setup>
import {useRouter} from "vue-router";
import {SystemPages} from "@/application/common/const.ts";

const props = defineProps<{
  id?: number;
  no?: string;
  display?: string;
}>()

const router = useRouter();

const handleOpenTechnicManual = () => {
  if (props.id) {
    router.push({
      name: SystemPages.technic_manual_mgr,
      query: {id: props.id}
    });
  }
};
</script>