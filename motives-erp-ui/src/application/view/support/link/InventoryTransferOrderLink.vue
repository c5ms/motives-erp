<template>
  <el-link type="primary" @click="handleClick">
    <slot>{{ transferNo || transferId }}</slot>
  </el-link>
</template>

<script lang="ts" setup>
import {useRouter} from "vue-router";
import {SystemPages} from "@/application/common/const.ts";

const props = defineProps<{
  transferId?: number | null;
  transferNo?: string;
}>()

const router = useRouter();

const handleClick = () => {
  if (props.transferId) {
    router.push({name: SystemPages.inventory_transfer_order, query: {id: props.transferId}})
  }
}
</script>
