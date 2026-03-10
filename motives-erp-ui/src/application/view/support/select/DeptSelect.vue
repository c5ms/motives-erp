<template>
  <el-select v-model="input"
             :disabled="disabled"
             :empty-values="[null, undefined]"
             :loading="loading"
             :value-on-clear="null"
             clearable
             default-first-option
             filterable
             placeholder="请选择部门"
             @change="onSelect"
             @focus="load()">
    <template #header>
      <el-button :icon="Refresh" type="primary" @click="load(true)">刷新</el-button>
    </template>
    <el-option v-for="item in items"
               :key="item.deptId"
               :label="item.name"
               :value="item.deptId">
      <div class="flex justify-between">
        <span>{{ item.name }}</span>
      </div>
    </el-option>
  </el-select>
</template>

<script lang="ts" setup>
import {onMounted, ref} from "vue";
import {Refresh} from "@element-plus/icons-vue";
import dingDeptApi from "@/application/api/dingDeptApi.ts";
import type {DingDeptDto} from "@/application/model/dto/DingDeptDto.ts";

defineProps<{
  disabled?: boolean
}>()

const emits = defineEmits(['change'])
const input = defineModel<number | null>()
const items = ref<DingDeptDto[]>([])
const loading = ref(false)

const load = async (force = false) => {
  if (!force && (loading.value || items.value.length > 0)) return
  try {
    loading.value = true
    items.value = await dingDeptApi.searchDept({}) || []
  } finally {
    loading.value = false
  }
}

const onSelect = (value: number | null) => {
  input.value = value
  const selectedDept = items.value.find((item: any) => item.deptId === value) || null
  emits('change', value, selectedDept)
}

onMounted(() => load())
</script>
