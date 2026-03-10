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
import {onMounted, ref} from "vue";
import {Refresh} from "@element-plus/icons-vue";
import {get} from "@vueuse/core";
import clauseApi from "@/application/api/clauseApi.ts";
import type {ClauseDto} from "@/application/model/dto/ClauseDto"
import ClauseStatus from "@/application/model/enums/ClauseStatus.ts";

const props = defineProps<{
  disabled?: boolean
  type: string
}>()

const emits = defineEmits(['change'])
const input = defineModel<number | null>()
const items = ref<ClauseDto[]>([])
const loading = ref(false)

const load = async (force = false) => {
  if (!force && (loading.value || items.value.length > 0)) return
  try {
    loading.value = true
    const result = await clauseApi.query({type: props.type, status: ClauseStatus.ENABLED.name} as any, {page: 0, size: 100}) as any
    items.value = result.items || []
  } finally {
    loading.value = false
  }
}

const onSelect = (value: any) => {
  input.value = value
  const dto = items.value.filter(item => item.id === value)[0]!
  emits('change', get(dto))
}

onMounted(() => load())
</script>

