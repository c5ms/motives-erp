<template>
  <el-autocomplete
    v-model="display"
    :append-to="body"
    :debounce="300"
    :disabled="disabled === true"
    :fetch-suggestions="search"
    :trigger-on-focus="false"
    clearable
    placeholder="请选择排产计划"
    @clear="clear"
    @dblclick.stop.prevent="showSelectWindow = true"
    @select="handleSelectItem"
  >
    <template #default="{ item }">
      <div class="flex items-center">
        <span class="grow">{{ item.bulkOrder?.no ?? '–' }}</span>
        <span v-if="item.factory?.shortName" class="text-gray-400 text-sm ml-1">{{ item.factory.shortName }}</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>
  <production-schedule-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue";
import { Search } from "@element-plus/icons-vue";
import { useDebounceFn } from "@vueuse/core";
import ProductionScheduleSelectWindow from "@/application/view/support/select/ProductionScheduleSelectWindow.vue";
import bulkShipmentApi from "@/application/api/bulkShipmentApi.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import type { ProductionScheduleDto } from "@/application/model/dto/ProductionScheduleDto.ts";

defineProps<{ disabled?: boolean }>();

const body = window.document.body;
const emits = defineEmits<{ select: [item: ProductionScheduleDto | null] }>();

const display = ref("");
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<ProductionScheduleDto | null>(null);
const modelValue = defineModel<number | null>();

const cachedList = ref<ProductionScheduleDto[]>([]);

function getDisplayText(schedule: ProductionScheduleDto | null): string {
  if (!schedule) return "";
  const no = schedule.bulkOrder?.no ?? "";
  const factory = schedule.factory?.shortName ?? schedule.factory?.name ?? "";
  return [no, factory].filter(Boolean).join(" ");
}

const load = async (id: number | null) => {
  if (!id) {
    display.value = "";
    selected.value = null;
    emits("select", null);
    return;
  }
  if (loading.value) return;
  loading.value = true;
  try {
    const schedule = await productionScheduleApi.getById(id);
    if (schedule) select(schedule);
    else clear();
  } finally {
    loading.value = false;
  }
};

const clear = () => {
  modelValue.value = null;
  selected.value = null;
  display.value = "";
  emits("select", null);
};

const search = async (queryString: string, cb: (list: ProductionScheduleDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    if (cachedList.value.length === 0) {
      const list = await bulkShipmentApi.listAvailableSchedules();
      cachedList.value = list ?? [];
    }
    const k = queryString.trim().toLowerCase();
    const filtered = cachedList.value.filter(
      (s) =>
        s.bulkOrder?.no?.toLowerCase().includes(k) ||
        s.customer?.shortName?.toLowerCase().includes(k) ||
        s.style?.styleNo?.toLowerCase().includes(k) ||
        [s.bulkOrder?.po, s.bulkOrder?.poItem].filter(Boolean).join("-").toLowerCase().includes(k) ||
        s.factory?.shortName?.toLowerCase().includes(k)
    );
    cb(filtered);
  } catch {
    cb([]);
  } finally {
    loading.value = false;
  }
};

const select = (schedule: ProductionScheduleDto | null) => {
  if (!schedule?.id) {
    clear();
    return;
  }
  modelValue.value = schedule.id;
  selected.value = schedule;
  display.value = getDisplayText(schedule);
  emits("select", schedule);
};

const handleSelectItem = (item: ProductionScheduleDto) => select(item);

const debouncedLoad = useDebounceFn(load, 300);

watch(
  modelValue,
  (newId) => {
    if (newId !== selected.value?.id) debouncedLoad(newId ?? null);
  },
  { immediate: true }
);
</script>
