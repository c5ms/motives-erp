<template>
  <el-select v-model="input"
             :disabled="disabled===true?true:undefined"
             :empty-values="[null, undefined]"
             :loading="loading"
             :value-on-clear="null"
             clearable
             default-first-option
             filterable
             placeholder="请选择往来帐户"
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
import {onMounted, ref} from "vue";
import {Refresh} from "@element-plus/icons-vue";
import {get} from "@vueuse/core";
import companyApi from "@/application/api/companyApi.ts";
import type {CompanyDto} from "@/application/model/dto/CompanyDto"
import CompanyStatus from "@/application/model/enums/CompanyStatus.ts";

defineProps<{
  disabled?: boolean
}>()

const emits = defineEmits(['change'])
const input = defineModel<number | null>()
const items = ref<CompanyDto[]>([])
const loading = ref(false)

const load = async (force = false) => {
  if (!force && (loading.value || items.value.length > 0)) return
  try {
    loading.value = true
    items.value = await companyApi.list({status: CompanyStatus.ENABLED.name} as any)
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

