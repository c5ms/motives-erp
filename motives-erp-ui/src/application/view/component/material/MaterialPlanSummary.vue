<template>
  <div class="bg-blue-50 rounded p-2 overflow-hidden border border-gray-300">
    <div class="flex items-center  space-x-2">
      <span class="text-orange-600 font-semibold">{{ plan.supplier?.shortName }}</span>
      <span class="text-orange-600 font-semibold">{{ plan.material?.name || '-' }}</span>
      <span class="text-orange-600 font-semibold">({{ plan.material?.supplierProductNo || '-' }})</span>
    </div>
    <div class="flex items-center justify-between space-x-2">
      <div class="flex items-center space-x-1">
        <span class="text-gray-500">颜色/尺码：</span>
        <span class="text-orange-600 font-semibold">{{ plan.materialColor || '-' }}</span>
        <span class="text-gray-400">/</span>
        <span class="text-orange-600 font-semibold">{{ plan.materialSize || '-' }}</span>
      </div>
      <div class="flex items-center space-x-1">
        <span class="text-gray-500">单耗：</span>
        <span class="text-orange-600 font-semibold">{{ plan.bulkMaterial?.consumption }}</span>
        <span>+</span>
        <span class="text-orange-600 font-semibold">{{ plan.bulkMaterial?.lossRate }}%</span>
        <span>=</span>
        <span class="text-orange-600 font-semibold">{{ utils.formatter.number((plan.bulkMaterial?.consumption || 0) + (plan.bulkMaterial?.lossRate ?? 0) / 100, {digits: 2}) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import utils from "@/framework/util/Utils.ts";

defineProps<{
  plan: MaterialPlanDto;
}>();
</script>

