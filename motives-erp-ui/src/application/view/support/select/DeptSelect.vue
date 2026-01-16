<template>
  <el-select
    v-model="input"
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
    <el-option
      v-for="item in items"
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
import useDeptList from "./store/DeptList.ts"
import {onMounted} from "vue";
import {Refresh} from "@icon-park/vue-next";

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
