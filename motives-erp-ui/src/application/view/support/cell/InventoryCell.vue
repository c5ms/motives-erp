<template>
  <div v-if="inventory" :class="{'rich-cell-box':border}" class="text-xs">
    <div v-if="inventory.material" class="space-y-1">
      <div class="font-semibold">
        <span>#{{ inventory.id }}</span>
        <span v-if="inventory.material.supplierMaterialNo" class="ml-1">{{ inventory.material.supplierMaterialNo }}</span>
      </div>
      <div class="text-gray-600">
        <span>{{ inventory.material.invoiceName }}</span>
        <span v-if="inventory.material.color" class="ml-1">({{ inventory.material.color }})</span>
      </div>
      <div v-if="inventory.supplier" class="text-gray-500">
        <span>供应商: {{ inventory.supplier.shortName }}</span>
      </div>
      <div v-if="inventory.factory" class="text-gray-500">
        <span>工厂: {{ inventory.factory.shortName }}</span>
      </div>
      <div class="flex justify-between pt-1 border-t border-gray-200">
        <span class="text-gray-500">可用:</span>
        <span class="text-green-600 font-semibold">
          {{ formatNumber(inventory.availableQty) }}
          {{ inventory.material?.baseUnit ? unitLabel(inventory.material.baseUnit) : '' }}
        </span>
      </div>
    </div>
    <span v-else class="text-gray-400">-</span>
  </div>
  <span v-else class="text-gray-400">-</span>
</template>

<script lang="ts" setup>
import type { InventoryDto } from "@/application/model/dto/InventoryDto";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";

const props = withDefaults(defineProps<{
  inventory?: InventoryDto | null;
  border?: boolean;
}>(), {
  border: false
})

const formatNumber = (value?: number | null) => {
  if (value == null) {
    return "-";
  }
  return utils.formatter.number(value, {digits: 2});
};

const unitLabel = (code?: string | null) => {
  if (!code) {
    return ''
  }
  return BizDictionary.MaterialUnit.findLabel(code) || code
}
</script>
