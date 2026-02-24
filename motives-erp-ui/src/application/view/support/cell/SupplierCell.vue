<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold">
      <span>{{ props.supplier?.shortName }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.supplier?.code }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.supplier?.name }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type {SupplierDto} from "@/application/model/dto/SupplierDto.ts";

const props = defineProps<{
  supplier?: Partial<SupplierDto>;
  border?: boolean;
}>();
</script>

