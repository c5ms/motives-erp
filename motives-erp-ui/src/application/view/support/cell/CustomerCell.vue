<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold">
      <span>{{ props.customer?.shortName }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.customer?.name }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>编码：</span>
      <span>{{ props.customer?.code }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>

import type {CustomerDto} from "@/application/model/dto/CustomerDto.ts";

const props = defineProps<{
  customer?: Partial<CustomerDto>;
  border?: boolean;
}>();
</script>

