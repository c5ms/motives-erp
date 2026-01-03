<template>
  <el-select v-model="input"
             filterable
             clearable
             placeholder="请选择公司抬头"
             :disabled="disabled"
             :loading="loading"
             @change="onSelect"
             @focus="load()"
             default-first-option
             :empty-values="[null, undefined]"
             :value-on-clear="null">
    <template #header>
      <el-button type="primary" :icon="Refresh" @click="load(true)">刷新</el-button>
    </template>
    <el-option v-for="item in items"
               :key="item.id"
               :value="item.id"
               :label="item.name">
      <div class="flex justify-between">
        <span>{{ item.name }}</span>
        <span v-if="item.unifiedCode" class="text-gray-400">({{ item.unifiedCode }})</span>
      </div>
    </el-option>
  </el-select>
</template>

<script setup lang="ts">
import useCompanyProfileList from "@/application/view/component/support/store/CompanyProfileList.ts";
import {onMounted} from "vue";
import {Refresh} from "@icon-park/vue-next";
import {get} from "@vueuse/core";

defineProps<{
  disabled?: boolean
}>()

const emits = defineEmits(['change'])
const input = defineModel<number | null>()
const {load, items, loading} = useCompanyProfileList()

const onSelect = (value: any) => {
  input.value = value
  const dto = items.value.filter(item => item.id === value)[0]!
  emits('change', get(dto))
}

onMounted(() => load())
</script>

