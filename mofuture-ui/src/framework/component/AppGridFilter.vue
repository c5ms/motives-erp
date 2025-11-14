<template>
  <div class="inline-block w-64">
    <el-input v-model.trim="input" :placeholder="searchPlaceholder" clearable>
      <template #prefix>
        <app-icon :icon="filerIcon" theme="filled"/>
      </template>
    </el-input>
  </div>
</template>


<script setup lang="ts">

import {Filter as filerIcon} from "@icon-park/vue-next";
import AppIcon from "@/framework/component/AppIcon.vue";
import {ref, watch} from "vue";

const input = ref('')

withDefaults(defineProps<{
  searchPlaceholder?: string;
  modelValue: string,
}>(), {
  searchPlaceholder: '过滤结果'
});

const emit = defineEmits(['update:modelValue'])

watch(() => input.value, (value) => {
  emit('update:modelValue', value)
})
</script>


<style scoped>

</style>
