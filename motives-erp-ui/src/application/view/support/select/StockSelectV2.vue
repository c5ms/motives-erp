<template>
  <div class="flex items-center gap-1 w-full">
    <el-input
      v-model="display"
      :disabled="disabled"
      readonly
      clearable
      placeholder="请选择库存"
      class="flex-1"
      @clear="clear"
      @click="showSelectWindow = true"
    >
      <template #suffix>
        <el-button :disabled="disabled" :icon="Search" link @click.stop="showSelectWindow = true"/>
      </template>
    </el-input>
  </div>

  <stock-select-window v-model="showSelectWindow" @change="onSelect"/>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Search } from '@element-plus/icons-vue';
import StockSelectWindow from '@/application/view/support/select/StockSelectWindow.vue';
import stockApi from '@/application/api/stockApi.ts';
import type { StockDto } from '@/application/model/dto/StockDto.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';

const props = withDefaults(
  defineProps<{
    disabled?: boolean;
  }>(),
  { disabled: false }
);

const emits = defineEmits<{
  select: [stock: StockDto | null];
}>();

const modelValue = defineModel<number | null>();
const display = ref('');
const showSelectWindow = ref(false);
const selected = ref<StockDto | null>(null);

const buildDisplay = (stock: StockDto | null) => {
  if (!stock?.id) return '';
  const code = stock.material?.code || stock.material?.invoiceName || stock.material?.internalArticle || '-';
  const qty = stock.availableQty != null ? stock.availableQty : '';
  const unit = stock.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(stock.material.purchaseUnit) : '';
  return `${code} #${stock.id} (可用: ${qty} ${unit})`;
};

const clear = () => {
  modelValue.value = null;
  selected.value = null;
  display.value = '';
  emits('select', null);
};

const onSelect = (stock: StockDto | null) => {
  if (!stock?.id) {
    clear();
    return;
  }
  modelValue.value = stock.id;
  selected.value = stock;
  display.value = buildDisplay(stock);
  emits('select', stock);
};

const load = async (id: number | null) => {
  if (!id) {
    clear();
    return;
  }
  try {
    const stock = await stockApi.getById(id);
    if (stock) onSelect(stock);
    else clear();
  } catch {
    clear();
  }
};

watch(modelValue, (id) => {
  if (id !== selected.value?.id) load(id ?? null);
}, { immediate: true });
</script>
