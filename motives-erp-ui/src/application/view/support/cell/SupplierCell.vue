<template>
  <div class="space-y-0.5">
    <div class="font-semibold">
      <span>{{ props.supplier?.shortName }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.supplier?.name }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type SupplierVo from "@/application/model/vo/SupplierVo.ts";

const props = defineProps<{
  supplier?: SupplierVo;
}>();
</script>

