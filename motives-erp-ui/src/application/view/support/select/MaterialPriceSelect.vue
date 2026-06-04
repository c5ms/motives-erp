<template>
  <el-select
    v-model="modelValue"
    :disabled="disabled || !materialId"
    :loading="loading"
    :placeholder="materialId ? '选择物料价格' : '请先选择采购物料'"
    clearable
    filterable
    @change="handleChange"
  >
    <el-option v-if="disabledPriceOption" :label="disabledPriceOption.label" :value="disabledPriceOption.id" disabled>
      <div class="flex justify-between items-center w-full">
        <div>
          <span v-if="disabledPriceOption.price.no" class="text-gray-400 mr-1">{{ disabledPriceOption.price.no }} |</span>
          <span class="text-gray-400">{{ getPriceTypeLabel(disabledPriceOption.price.priceType!) }}</span>
          <span v-if="disabledPriceOption.price.priceType === 'EXCLUSIVE' && disabledPriceOption.price.customer?.shortName" class="text-gray-400 text-sm ml-1">({{ disabledPriceOption.price.customer.shortName }})</span>
          <el-tag type="warning" size="small" class="ml-1">已禁用</el-tag>
        </div>
      </div>
    </el-option>
    <el-divider v-if="disabledPriceOption && enabledPrices.length > 0" />
    <el-option v-for="price in enabledPrices" :key="price.id" :label="buildLabel(price)" :value="price.id">
      <div class="flex justify-between items-center w-full">
        <div>
          <span v-if="price.no" class="text-gray-500 mr-1">{{ price.no }} |</span>
          <span class="font-semibold">{{ getPriceTypeLabel(price.priceType!) }}</span>
          <span v-if="price.priceType === 'EXCLUSIVE' && price.customer?.shortName" class="text-gray-500 text-sm ml-1">({{ price.customer.shortName }})</span>
        </div>
        <div class="text-green-600 font-semibold">
          {{ price.price }} {{ bizDictionary.Currency.findLabel(price.currency!) }}
        </div>
      </div>
    </el-option>
  </el-select>
</template>

<script lang="ts" setup>
import { ref, watch, computed } from 'vue';
import materialPriceApi from '@/application/api/materialPriceApi.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import type { MaterialPriceDto } from '@/application/model/dto/MaterialPriceDto';
import { MaterialPriceTypeLabels } from '@/application/model/enums/MaterialPriceType';

defineOptions({
  inheritAttrs: false,
});

const props = defineProps<{
  materialId?: number;
  disabled?: boolean;
}>();

const modelValue = defineModel<number | null>();

const emits = defineEmits<{
  select: [price: MaterialPriceDto | undefined];
}>();

const allPrices = ref<MaterialPriceDto[]>([]);
const loading = ref(false);
const selectedPrice = ref<MaterialPriceDto | null>(null);

const getPriceTypeLabel = (type: string) => {
  return MaterialPriceTypeLabels[type as keyof typeof MaterialPriceTypeLabels] || type;
};

const buildLabel = (price: MaterialPriceDto) => {
  const noPrefix = price.no ? `${price.no} | ` : '';
  const prefix = getPriceTypeLabel(price.priceType!);
  if (price.priceType === 'EXCLUSIVE' && price.customer?.shortName) {
    return `${noPrefix}${prefix}(${price.customer.shortName}) ${price.price} ${bizDictionary.Currency.findLabel(price.currency!)}`;
  }
  return `${noPrefix}${prefix} ${price.price} ${bizDictionary.Currency.findLabel(price.currency!)}`;
};

const enabledPrices = computed(() => {
  return allPrices.value.filter(p => p.disabled !== true).sort((a, b) => (a.price || 0) - (b.price || 0));
});

const disabledPriceOption = computed(() => {
  if (!modelValue.value) return null;
  const price = allPrices.value.find(p => p.id === modelValue.value);
  if (price && price.disabled === true) {
    return {
      id: price.id,
      label: buildLabel(price),
      price,
    };
  }
  return null;
});

const loadPrices = async () => {
  if (!props.materialId) {
    allPrices.value = [];
    selectedPrice.value = null;
    modelValue.value = null;
    emits('select', undefined);
    return;
  }
  loading.value = true;
  try {
    const result = await materialPriceApi.listEnabledByMaterial(props.materialId);
    allPrices.value = result;
    if (modelValue.value) {
      selectedPrice.value = allPrices.value.find(p => p.id === modelValue.value) || null;
      emits('select', selectedPrice.value || undefined);
    }
  } catch (error) {
    console.error('加载价格列表失败:', error);
    allPrices.value = [];
  } finally {
    loading.value = false;
  }
};

const handleChange = (id: number | null) => {
  if (!id) {
    selectedPrice.value = null;
    emits('select', undefined);
    return;
  }
  selectedPrice.value = allPrices.value.find(p => p.id === id) || null;
  emits('select', selectedPrice.value || undefined);
};

watch(
  () => props.materialId,
  (newMaterialId, oldMaterialId) => {
    if (oldMaterialId === undefined) {
      loadPrices();
    } else if (newMaterialId !== oldMaterialId) {
      modelValue.value = null;
      selectedPrice.value = null;
      emits('select', undefined);
      loadPrices();
    } else if (newMaterialId && !allPrices.value.length) {
      loadPrices();
    }
  },
  { immediate: true }
);

watch(modelValue, (newId) => {
  if (newId && allPrices.value.length > 0) {
    selectedPrice.value = allPrices.value.find(p => p.id === newId) || null;
    emits('select', selectedPrice.value || undefined);
  }
});
</script>