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
    @select="select"
  >
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.no }} - {{ item.loadingNo }} ({{ item.customer?.shortName || '-' }})</span>
      </div>
    </template>
  </el-autocomplete>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import { useDebounceFn } from '@vueuse/core';

defineOptions({
  inheritAttrs: false,
});

defineProps<{
  disabled?: boolean;
}>();

const body = window.document.body;

const emits = defineEmits<{
  select: [shipmentOrder: ShipmentOrderDto | null];
}>();

const display = ref('');
const loading = ref(false);
const selected = ref<ShipmentOrderDto | null>(null);
const modelValue = defineModel<number | null>();

const load = async (id: number | null) => {
  if (!id) {
    display.value = '';
    selected.value = null;
    return;
  }

  if (loading.value) {
    return;
  }

  loading.value = true;
  try {
    const shipmentOrder = await shipmentOrderApi.getById(id);
    if (shipmentOrder) {
      select(shipmentOrder);
    } else {
      clear();
    }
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

const search = async (queryString: string, cb: (list: ShipmentOrderDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    const res = await shipmentOrderApi.query({ no: queryString.trim() }, { page: 1, size: 20 });
    const list = res?.items ?? [];
    cb(list);
  } catch {
    cb([]);
  } finally {
    loading.value = false;
  }
};

const select = (shipmentOrder: ShipmentOrderDto | null) => {
  if (!shipmentOrder?.id) {
    clear();
    return;
  }
  modelValue.value = shipmentOrder.id;
  selected.value = shipmentOrder;
  display.value = `${shipmentOrder.no} - ${shipmentOrder.loadingNo} (${shipmentOrder.customer?.shortName || '-'})`;
  emits('select', shipmentOrder);
};

const debouncedLoadShipmentOrder = useDebounceFn(load, 300);

watch(
  modelValue,
  newId => {
    if (newId !== selected.value?.id) {
      debouncedLoadShipmentOrder(newId!);
    }
  },
  { immediate: true },
);
</script>
