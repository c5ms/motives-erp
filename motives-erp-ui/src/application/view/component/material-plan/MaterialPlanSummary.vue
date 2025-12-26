<template>
  <div class="bg-green-50 rounded p-2 overflow-hidden border border-gray-300">
    <div class="flex justify-between">
      <div class="flex w-52 items-center ">
        <span class="text-gray-500">部位：</span>
        <span>{{ plan.salesOrderMaterial?.part || '-' }}</span>
        <span>&nbsp;</span>
        <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="plan.salesOrderMaterial?.category" plain/>
        <span class="inline-block mx-1">-</span>
        <app-dict-render v-if="plan.salesOrderMaterial?.category === MaterialCategory.FABRIC.name" :dictionary="bizDictionary.FabricType" :value="plan.salesOrderMaterial?.subcategory" plain/>
        <app-dict-render v-if="plan.salesOrderMaterial?.category === MaterialCategory.ACCESSORY.name" :dictionary="bizDictionary.AccessoryType" :value="plan.salesOrderMaterial?.subcategory" plain/>
      </div>
      <div class="flex grow">
<!--        <span class="text-gray-500">物料：</span>-->
        <span class="text-orange-600 font-semibold">{{ plan.material?.name || '-' }}</span>
      </div>
      <div class="flex ">
        <span class="text-gray-500">单耗：</span>
        <span class="text-orange-600 font-semibold">{{ plan.salesOrderMaterial?.consumption }}</span>
        <span>+</span>
        <span class="text-orange-600 font-semibold">{{ plan.salesOrderMaterial?.lossRate }}%</span>
        <span>=</span>
        <span class="text-orange-600 font-semibold">{{ utils.formatter.number((plan.salesOrderMaterial?.consumption || 0) + (plan.salesOrderMaterial?.lossRate ?? 0) / 100, {digits: 2}) }}</span>
      </div>
    </div>
    <div>
      <div class="flex items-center ">
        <span class="text-gray-500">成分：</span>
        <span class="text-sm">{{ plan.salesOrderMaterial?.composition }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";

defineProps<{
  plan: MaterialPlanDto;
}>();
</script>

