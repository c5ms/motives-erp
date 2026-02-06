<template>
  <el-select v-model="input"
             :disabled="disabled===true?true:undefined"
             :empty-values="[null, undefined]"
             :loading="loading"
             :value-on-clear="null"
             clearable
             default-first-option
             filterable
             placeholder="请选择公司抬头"
             @change="onSelect"
             @focus="load()">
    <template #header>
      <el-button :icon="Refresh" type="primary" @click="load(true)">刷新</el-button>
    </template>
    <el-option v-for="item in items"
               :key="item.id"
               :label="item.name"
               :value="item.id">
      <div class="flex justify-between">
        <span>{{ item.name }}</span>
        <span v-if="item.unifiedCode" class="text-gray-400">({{ item.unifiedCode }})</span>
      </div>
    </el-option>
  </el-select>
</template>

<script lang="ts" setup>
import useCompanyProfileList from "@/application/view/support/select/store/CompanyProfileList.ts";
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

