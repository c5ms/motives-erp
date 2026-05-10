<template>
  <div class="flex items-center gap-1 w-full">
    <el-input v-model="display" v-bind="$attrs" :disabled="disabled" readonly class="flex-1" @clear="clear" @click="showSelectWindow = true">
      <template #suffix>
        <el-button :disabled="disabled" :icon="Search" link @click.stop="showSelectWindow = true" />
      </template>
    </el-input>
  </div>

  <warehouse-select-window v-model="showSelectWindow" @change="onSelect" />
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Search } from '@element-plus/icons-vue';
import WarehouseSelectWindow from '@/application/view/support/select/WarehouseSelectWindow.vue';
import warehouseApi from '@/application/api/warehouseApi.ts';
import type { WarehouseDto } from '@/application/model/dto/WarehouseDto.ts';

defineOptions({
  inheritAttrs: false,
});

const props = withDefaults(
  defineProps<{
    disabled?: boolean;
  }>(),
  { disabled: false },
);

const emits = defineEmits<{
  select: [warehouse: WarehouseDto | null];
}>();

const modelValue = defineModel<number | null>();
const display = ref('');
const showSelectWindow = ref(false);
const selected = ref<WarehouseDto | null>(null);

const buildDisplay = (warehouse: WarehouseDto | null) => {
  if (!warehouse?.id) return '';
  return `${warehouse.shortName || warehouse.name || '-'} #${warehouse.id}`;
};

const clear = () => {
  modelValue.value = null;
  selected.value = null;
  display.value = '';
  emits('select', null);
};

const onSelect = (warehouse: WarehouseDto | null) => {
  if (!warehouse?.id) {
    clear();
    return;
  }
  modelValue.value = warehouse.id;
  selected.value = warehouse;
  display.value = buildDisplay(warehouse);
  emits('select', warehouse);
};

const load = async (id: number | null) => {
  if (!id) {
    clear();
    return;
  }
  try {
    const warehouse = await warehouseApi.getById(id);
    if (warehouse) onSelect(warehouse);
    else clear();
  } catch {
    clear();
  }
};

watch(
  modelValue,
  id => {
    if (id !== selected.value?.id) load(id ?? null);
  },
  { immediate: true },
);
</script>