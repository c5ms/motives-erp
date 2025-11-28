<template>
  <el-select
    v-model="materialIdNumber"
    filterable
    clearable
    placeholder="请选择物料"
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
      :key="item.id"
      :value="item.id"
      :label="item.name">
      <div class="flex justify-between">
        <span>{{ item.name }}</span>
        <span v-if="item.subcategory" class="text-gray-400">({{ item.subcategory }})</span>
      </div>
    </el-option>
  </el-select>
</template>

<script setup lang="ts">
import useMaterialList from "@/application/view/component/select/store/MaterialList.ts"
import {computed, onMounted} from "vue";
import {Refresh} from "@icon-park/vue-next";
import {MaterialCategory} from "@/application/common/enums.ts";

const props = defineProps<{
  disabled?: boolean
  category?: MaterialCategory
}>()

const emits = defineEmits(['change'])
const input = defineModel<string | null>()
const {load, items, loading} = useMaterialList(props.category)

const materialIdNumber = computed({
  get: () => {
    if (!input.value) return null
    const num = typeof input.value === 'string' ? parseInt(input.value) : input.value
    return isNaN(num) ? null : num
  },
  set: (value: number | null) => {
    input.value = value ? String(value) : null
  }
})

const onSelect = (value: number | null) => {
  materialIdNumber.value = value
  emits('change', value ? String(value) : null)
}

onMounted(() => load())
</script>

