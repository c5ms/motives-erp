<template>
  <el-select
    v-model="selectedId"
    :placeholder="placeholder"
    :disabled="disabled"
    :clearable="clearable"
    filterable
    @change="handleChange"
  >
    <el-option
      v-for="dept in departments"
      :key="dept.deptId"
      :label="dept.name"
      :value="dept.deptId"
    />
  </el-select>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue';
import dingDeptApi from '@/application/api/dingDeptApi.ts';
import type { DingDeptDto } from '@/application/model/dto/DingDeptDto.ts';

const props = defineProps<{
  modelValue?: number;
  disabled?: boolean;
  clearable?: boolean;
  placeholder?: string;
}>();

const emits = defineEmits<{
  (e: 'update:modelValue', value: number | undefined): void;
  (e: 'select', value: DingDeptDto | undefined): void;
}>();

const selectedId = ref<number | undefined>(props.modelValue);
const departments = ref<DingDeptDto[]>([]);

watch(() => props.modelValue, (v) => {
  selectedId.value = v;
});

const handleChange = (value: number | undefined) => {
  emits('update:modelValue', value);
  const dept = departments.value.find(d => d.deptId === value);
  emits('select', dept);
};

const loadDepartments = async () => {
  try {
    const result = await dingDeptApi.list();
    departments.value = result[0].children ?? [];
  } catch (e) {
    departments.value = [];
  }
};

onMounted(loadDepartments);
</script>
