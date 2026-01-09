<template>
  <div class="space-y-0.5">
    <div class="font-semibold">
      <span>{{ props.preparation?.no }}</span>
    </div>
    <div class="grid grid-cols-2">
      <div class="text-xs text-gray-500">
        <span>原因：</span>
        <app-dict-render :dictionary="SysDictionary.MaterialPreparationPurpose" :value="props.preparation?.purpose" plain/>
      </div>
      <div>

      </div>
      <div class="text-xs text-gray-500">
        <span>款号：</span>
        <span>{{ props.preparation?.styleNo }}</span>
      </div>
      <div v-if="props.preparation?.season" class="text-xs text-gray-500">
        <span>季节：</span>
        <span>{{ props.preparation.season }}</span>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type MaterialPreparationDto from "@/application/model/dto/MaterialPreparationDto.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

const props = defineProps<{
  preparation?: MaterialPreparationDto;
}>();
</script>
