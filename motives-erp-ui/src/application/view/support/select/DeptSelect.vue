<template>
  <el-select
    v-model="input"
    filterable
    clearable
    placeholder="请选择部门"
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
    <el-option
      v-for="item in items"
      :key="item.deptId"
      :value="item.deptId"
      :label="item.name">
      <div class="flex justify-between">
        <span>{{ item.name }}</span>
      </div>
    </el-option>
  </el-select>
</template>

<script setup lang="ts">
import useDeptList from "./store/DeptList.ts"
import {computed, onMounted} from "vue";
import {Refresh} from "@icon-park/vue-next";
import XEUtils from "xe-utils/ctor";

defineProps<{
  disabled?: boolean
}>()

const emits = defineEmits(['change'])
const input = defineModel<number | null>()
const {load, items, loading} = useDeptList()

const onSelect = (value: number | null) => {
  input.value = value
  // 找到对应的部门对象并传递
  const selectedDept = items.value.find((item: any) => item.deptId === value) || null
  emits('change', value, selectedDept)
}


onMounted(() => load())
</script>
