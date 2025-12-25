<template>
  <div class="bg-green-50 rounded p-2 overflow-hidden border border-gray-300">
    <div class=" items-center grid grid-cols-4 gap-1">
      <div class="flex items-center">
        <span class="text-gray-500">部位：</span>
        <span>{{ plan.salesOrderMaterial?.part || '-' }}</span>
      </div>
      <div class="flex items-center col-span-2">
        <span class="text-gray-500">物料：</span>
        <span class="text-orange-600 font-semibold">{{ plan.material?.name || '-' }}</span>
        <span>(</span>
        <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="plan.salesOrderMaterial?.category" plain/>
        <span class="inline-block mx-1">-</span>
        <app-dict-render v-if="plan.salesOrderMaterial?.category === MaterialCategory.FABRIC.name" :dictionary="bizDictionary.FabricType" :value="plan.salesOrderMaterial?.subcategory" plain/>
        <app-dict-render v-if="plan.salesOrderMaterial?.category === MaterialCategory.ACCESSORY.name" :dictionary="bizDictionary.AccessoryType" :value="plan.salesOrderMaterial?.subcategory" plain/>
        <span>)</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500">单耗：</span>
        <span class="text-orange-600 font-semibold">{{ plan.salesOrderMaterial?.consumption }}</span>
        <span>+</span>
        <span class="text-orange-600 font-semibold">{{ plan.salesOrderMaterial?.lossRate }}%</span>
        <span>=</span>
        <span class="text-orange-600 font-semibold">{{ utils.formatter.number((plan.salesOrderMaterial?.consumption || 0) + (plan.salesOrderMaterial?.lossRate ?? 0) / 100, {digits: 2}) }}</span>
      </div>
      <div class="flex items-center ">
        <span class="text-gray-500">成分：</span>
        <span class="text-sm">{{ plan.salesOrderMaterial?.composition }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type MaterialPlanDtoV2 from "@/application/model/dto/MaterialPlanDtoV2.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";

defineProps<{
  plan: MaterialPlanDtoV2;
}>();
</script>

