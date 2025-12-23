<template>
  <el-select v-model="input"
             filterable
             clearable
             placeholder="请选择供应商物料"
             :disabled="disabled"
             :loading="loading"
             @change="onSelect"
             @focus="load()"
             default-first-option
             :empty-values="[null, undefined]"
             :value-on-clear="null"
             style="width: 100%">
    <template #header>
      <el-button type="primary" :icon="Refresh" @click="load(true)">刷新</el-button>
    </template>
    <el-option v-for="item in items"
               :key="item.id"
               :value="item.id"
               :label="formatLabel(item)">
      <div class="flex justify-between">
        <span>{{ item.name }}</span>
        <span v-if="item.supplierProductNo" class="text-gray-400">[{{ item.supplierProductNo }}]</span>
      </div>
    </el-option>
  </el-select>
</template>

<script setup lang="ts">
import {Refresh} from "@icon-park/vue-next";
import {ref, watch} from "vue";
import supplierMaterialApi from "@/application/api/supplierMaterialApi.ts";
import type SupplierMaterialDto from "@/application/model/dto/SupplierMaterialDto.ts";

const props = withDefaults(defineProps<{
  supplierId?: number;
  materialId?: number;
  disabled?: boolean;
}>(), {
  disabled: false
});

const emits = defineEmits<{
  change: [supplierMaterial?: SupplierMaterialDto];
}>();

const input = defineModel<number | null>();
const items = ref<SupplierMaterialDto[]>([]);
const loading = ref(false);

const formatLabel = (item: SupplierMaterialDto): string => {
  const parts: string[] = [];
  if (item.name) parts.push(item.name);
  if (item.supplierProductNo) parts.push(`[${item.supplierProductNo}]`);
  return parts.join(' ') || '-';
};

const load = async (force = false) => {
  if (!props.supplierId || !props.materialId) {
    items.value = [];
    return;
  }
  if (loading.value && !force) {
    return;
  }
  try {
    loading.value = true;
    const materials = await supplierMaterialApi.list({
      supplierId: props.supplierId,
      materialId: props.materialId,
      status: 'ENABLED'
    });
    items.value = materials || [];
  } catch (e) {
    console.error('加载供应商物料失败:', e);
    items.value = [];
  } finally {
    loading.value = false;
  }
};

const onSelect = (value: number | null) => {
  input.value = value;
  if (value) {
    const selected = items.value.find(item => item.id === value);
    emits('change', selected);
  } else {
    emits('change', undefined);
  }
};

watch([() => props.supplierId, () => props.materialId], () => {
  load();
}, {immediate: true});

</script>

