<template>
  <el-autocomplete
    v-model="display"
    :append-to="body"
    :debounce="300"
    :disabled="disabled === true"
    :fetch-suggestions="search"
    :trigger-on-focus="false"
    clearable
    placeholder="请选择大货订单"
    @clear="clear"
    @dblclick.stop.prevent="showSelectWindow = true"
    @select="(item: BulkOrderDto) => select(item)"
  >
    <template #default="{ item }">
      <div class="flex items-center">
        <span class="grow">{{ item.no ?? '–' }}</span>
        <span v-if="item.customer?.shortName" class="text-gray-400 text-sm ml-1">{{ item.customer.shortName }}</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true" />
    </template>
  </el-autocomplete>
  <bulk-order-select-window v-model="showSelectWindow" @change="select" />
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Search } from '@element-plus/icons-vue';
import { useDebounceFn } from '@vueuse/core';
import BulkOrderSelectWindow from '@/application/view/domain/bulk/select/BulkOrderSelectWindow.vue';
import bulkOrderApi from '@/application/api/bulkOrderApi.ts';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';

defineProps<{ disabled?: boolean }>();

const body = window.document.body;
const emits = defineEmits<{ select: [item: BulkOrderDto | null] }>();

const display = ref('');
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<BulkOrderDto | null>(null);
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
    const item = await bulkOrderApi.getById(id);
    if (item) select(item);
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

const search = async (queryString: string, cb: (list: BulkOrderDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    const list = await bulkOrderApi.search(queryString.trim());
    cb(list ?? []);
  } catch {
    cb([]);
  } finally {
    loading.value = false;
  }
};

const select = (item: BulkOrderDto | null) => {
  if (!item?.id) {
    clear();
    return;
  }
  modelValue.value = item.id;
  selected.value = item;
  display.value = `${item.no ?? ''} ${item.customer?.shortName ?? ''}`.trim() || '–';
  emits('select', item);
};

const debouncedLoad = useDebounceFn(load, 300);

watch(
  modelValue,
  newId => {
    if (newId !== selected.value?.id) debouncedLoad(newId ?? null);
  },
  { immediate: true },
);
</script>
