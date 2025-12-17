<template>
  <el-select v-model="input"
             filterable
             clearable
             placeholder="请选择合同条款"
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
               :label="item.name"/>
  </el-select>
</template>

<script setup lang="ts">
import useClauseList from "@/application/view/component/select/store/ClauseList.ts";
import {onMounted} from "vue";
import {Refresh} from "@icon-park/vue-next";
import type ClauseDto from "@/application/model/dto/ClauseDto.ts";

defineProps<{
  disabled?: boolean
}>()

const emits = defineEmits(['change'])
const input = defineModel<number | null>()
const {load, items, loading} = useClauseList()

const onSelect = (value: number | null) => {
  input.value = value
  const clause = items.value.find(c => c.id === value) as ClauseDto | undefined
  emits('change', value, clause)
}

onMounted(() => load())
</script>

