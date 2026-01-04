<template>
  <div class="h-[5em]">
    <div class="font-semibold">
      <span>{{ props.supplier?.name }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>简称：</span>
      <span>{{ props.supplier?.shortName }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import type SupplierVo from "@/application/model/vo/SupplierVo.ts";

const props = defineProps<{
  supplier?: SupplierVo;
}>();
</script>

