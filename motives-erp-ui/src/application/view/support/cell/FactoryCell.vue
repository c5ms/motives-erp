<template>
  <div class="space-y-0.5">
    <div class="font-semibold">
      <span>{{ props.factory?.shortName }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.factory?.name }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";

const props = defineProps<{
  factory?: FactoryVo;
}>();
</script>

