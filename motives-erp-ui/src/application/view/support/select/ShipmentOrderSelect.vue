<template>
  <el-autocomplete
    v-model="display"
    :append-to="body"
    :debounce="300"
    :disabled="disabled === true ? true : undefined"
    :fetch-suggestions="search"
    :trigger-on-focus="false"
    clearable
    highlight-first-item
    @clear="clear"
    @dblclick.stop.prevent="showSelectWindow = true"
    @select="select"
  >
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.no }} - {{ item.loadingNo }} ({{ item.companyVo?.shortName || '-' }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true" />
    </template>
  </el-autocomplete>
  <shipment-order-select-window v-model="showSelectWindow" :effective-only="effectiveOnly" @change="select" />
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Search } from '@element-plus/icons-vue';
import { useDebounceFn } from '@vueuse/core';
import ShipmentOrderSelectWindow from '@/application/view/support/select/ShipmentOrderSelectWindow.vue';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';

const props = withDefaults(
  defineProps<{
    disabled?: boolean;
    effectiveOnly?: boolean;
  }>(),
  {
    effectiveOnly: true,
  },
);

const body = window.document.body;

const emits = defineEmits<{ select: [shipmentOrder: ShipmentOrderDto | null] }>();

const display = ref('');
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<ShipmentOrderDto | null>(null);
const modelValue = defineModel<number | null>();

const load = async (id: number | null) => {
  if (!id) {
    clear();
    return;
  }
  if (loading.value) return;
  loading.value = true;
  try {
    const shipmentOrder = await shipmentOrderApi.getById(id);
    if (shipmentOrder) select(shipmentOrder);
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

const search = async (queryString: string, cb: (list: ShipmentOrderDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    const res = await shipmentOrderApi.search(queryString.trim());
    let list = res ?? [];
    if (props.effectiveOnly) {
      list = list.filter(item => item.status === 'BOOKING' || item.status === 'BOOKED');
    }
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
  display.value = `${shipmentOrder.no} - ${shipmentOrder.loadingNo} (${shipmentOrder.companyVo?.shortName || '-'})`;
  emits('select', shipmentOrder);
};

const getBuyerName = (row: ShipmentOrderDto): string => {
  if (!row.buyerType) return '-';
  if (row.buyerType === 'CUSTOMER') return row.buyerCustomerVo?.shortName || '-';
  if (row.buyerType === 'COMPANY') return row.buyerCompanyVo?.shortName || '-';
  if (row.buyerType === 'FACTORY') return row.buyerFactoryVo?.shortName || '-';
  return '-';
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
