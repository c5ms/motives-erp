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
    @select="select"
  >
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.style?.bulkStyleNo }}/{{ item.color }}/{{ item.size }}</span>
        <span class="text-gray-400 text-sm ml-1">{{ item.customer?.shortName || '-' }}</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true" />
    </template>
  </el-autocomplete>

  <sample-garment-stock-select-window v-model="showSelectWindow" @change="handleWindowSelect" />
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Search } from '@element-plus/icons-vue';
import SampleGarmentStockSelectWindow from '@/application/view/domain/sample/select/SampleGarmentStockSelectWindow.vue';
import stockApi from '@/application/api/stockApi.ts';
import type { StockDto } from '@/application/model/dto/StockDto.ts';
import { useDebounceFn } from '@vueuse/core';

defineOptions({
  inheritAttrs: false,
});

defineProps<{
  disabled?: boolean;
}>();

const body = window.document.body;

const emits = defineEmits<{
  select: [stock: StockDto | null];
}>();

const display = ref('');
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<StockDto | null>(null);
const modelValue = defineModel<number | null>();

const load = async (id: number | null) => {
  if (!id) {
    display.value = '';
    selected.value = null;
    return;
  }
  if (loading.value) return;
  loading.value = true;
  try {
    const stock = await stockApi.getById(id);
    stock ? select(stock) : clear();
  } catch {
    clear();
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

const search = async (queryString: string, cb: (list: StockDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    const res = await stockApi.querySampleGarment({ bulkStyleNoKeyword: queryString.trim() }, { size: 20 });
    const list = res?.items ?? [];
    cb(list);
  } catch {
    cb([]);
  } finally {
    loading.value = false;
  }
};

const select = (stock: StockDto | null) => {
  if (!stock?.id) {
    clear();
    return;
  }
  modelValue.value = stock.id;
  selected.value = stock;
  display.value = `${stock.style?.bulkStyleNo || '-'}/${stock.color || '-'}/${stock.size || '-'} (${stock.customer?.shortName || '-'})`;
  emits('select', stock);
};

const handleWindowSelect = (stocks: StockDto[]) => {
  if (stocks && stocks.length > 0) {
    select(stocks[0]);
  } else {
    clear();
  }
};

const debouncedLoad = useDebounceFn(load, 300);

watch(
  modelValue,
  (newId) => {
    if (newId !== selected.value?.id) {
      debouncedLoad(newId!);
    }
  },
  { immediate: true }
);
</script>