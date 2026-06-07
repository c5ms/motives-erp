<template>
  <el-autocomplete
    v-model="display"
    v-bind="$attrs"
    :debounce="300"
    :disabled="disabled === true ? true : undefined"
    :fetch-suggestions="search"
    :trigger-on-focus="false"
    :append-to="body"
    highlight-first-item
    @clear="clear"
    @dblclick.stop.prevent="showSelectWindow = true"
    @select="handleSelectItem"
  >
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.invoiceName || item.internalArticle || item.supplierArticle || item.code || '-' }}</span>
        <span v-if="item.code" class="text-gray-400 text-sm ml-1">({{ item.code }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true" />
    </template>
  </el-autocomplete>

  <material-select-window v-model="showSelectWindow" :category="category" :supplier-id="supplierId" :customer-id="customerId" :status="status" :material-dev-order-id="materialDevOrderId" :unbound-only="unboundOnly" :require-enabled-price="requireEnabledPrice" @change="select" />
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Search } from '@element-plus/icons-vue';
import MaterialSelectWindow from '@/application/view/domain/material/select/MaterialSelectWindow.vue';
import materialApi from '@/application/api/materialApi.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import { useDebounceFn } from '@vueuse/core';

defineOptions({
  inheritAttrs: false,
});

const props = defineProps<{
  disabled?: boolean;
  category?: string;
  supplierId?: number;
  customerId?: number;
  showDetail?: boolean;
  status?: string;
  materialDevOrderId?: number;
  unboundOnly?: boolean;
  requireEnabledPrice?: boolean;
}>();

const body = window.document.body;

const emits = defineEmits<{
  select: [material: MaterialDto | null];
}>();

const display = ref('');
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<MaterialDto | null>(null);
const modelValue = defineModel<number | null>();

function getDisplayText(material: MaterialDto | null): string {
  if (!material) return '';
  if (props.showDetail && material.invoiceName) {
    const code = material.internalArticle || material.supplierArticle || material.customerArticle || material.code || '';
    return code ? `${material.invoiceName} - ${code}` : material.invoiceName;
  }
  return material.invoiceName || material.internalArticle || material.supplierArticle || material.customerArticle || material.code || '';
}

const load = async (id: number | null) => {
  if (!id) {
    display.value = '';
    selected.value = null;
    emits('select', null);
    return;
  }
  if (loading.value) return;
  loading.value = true;
  try {
    const material = await materialApi.getById(id);
    if (material) select(material);
    else clear();
  } finally {
    loading.value = false;
  }
};

const clear = () => {
  modelValue.value = null;
  selected.value = null;
  display.value = '';
  emits('select', null);
};

const search = async (queryString: string, cb: (list: MaterialDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    const res = await materialApi.search(queryString.trim(), props.category, props.supplierId, props.customerId, props.status, props.materialDevOrderId, props.unboundOnly, props.requireEnabledPrice);
    cb(res?.items ?? []);
  } catch {
    cb([]);
  } finally {
    loading.value = false;
  }
};

const select = (material: MaterialDto | null) => {
  if (!material?.id) {
    clear();
    return;
  }
  modelValue.value = material.id;
  selected.value = material;
  display.value = getDisplayText(material);
  emits('select', material);
};

const handleSelectItem = (item: MaterialDto) => select(item);

const debouncedLoad = useDebounceFn(load, 300);

watch(
  modelValue,
  newId => {
    if (newId !== selected.value?.id) debouncedLoad(newId!);
  },
  { immediate: true },
);
</script>
