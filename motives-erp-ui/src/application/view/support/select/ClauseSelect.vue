<template>
  <el-select v-model="input"
             :disabled="disabled===true?true:undefined"
             :empty-values="[null, undefined]"
             :loading="loading"
             :value-on-clear="null"
             clearable
             default-first-option
             filterable
             placeholder="请选择合同条款"
             @change="onSelect"
             @focus="load()">
    <template #header>
      <el-button :icon="Refresh" type="primary" @click="load(true)">刷新</el-button>
    </template>
    <el-option v-for="item in items"
               :key="item.id"
               :label="item.name"
               :value="item.id"/>
  </el-select>
</template>

<script lang="ts" setup>
import useClauseList from "@/application/view/support/select/store/ClauseList.ts";
import {onMounted} from "vue";
import {Refresh} from "@icon-park/vue-next";
import {get} from "@vueuse/core";

const props = defineProps<{
  disabled?: boolean
  type: string
}>()

const emits = defineEmits(['change'])
const input = defineModel<number | null>()
const {load, items, loading} = useClauseList(props.type)

const onSelect = (value: any) => {
  input.value = value
  const dto = items.value.filter(item => item.id === value)[0]!
  emits('change', get(dto))
}

onMounted(() => load())
</script>

