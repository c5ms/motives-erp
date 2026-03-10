<template>
  <el-autocomplete v-model="display"
                   :debounce="300"
                   :disabled="disabled===true?true:undefined"
                   :fetch-suggestions="search"
                   :trigger-on-focus="false"
                   append-to-body
                   highlight-first-item
                   clearable
                   @clear="clear"
                   placeholder="请选择库存"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="handleSelectItem">
    <template #default="{ item }">
      <div class="flex items-center justify-between">
        <span class="grow">{{ item.material?.invoiceName || item.material?.internalArticle || item.material?.supplierArticle || '-' }}</span>
        <span class="text-orange-600 font-semibold ml-2">
          {{ item.availableQty }} {{ getUnitLabel(item) }}
        </span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <inventory-select-window v-model="showSelectWindow" :material-id="materialId" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Search} from "@element-plus/icons-vue";
import InventorySelectWindow from "@/application/view/support/select/InventorySelectWindow.vue";
import inventoryApi from "@/application/api/inventoryApi.ts";
import type {InventoryDto} from "@/application/model/dto/InventoryDto";
import {useDebounceFn} from "@vueuse/core";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";

const props = defineProps<{
  disabled?: boolean;
  materialId?: number | null;
}>();

const emits = defineEmits<{
  select: [inventory: InventoryDto | null];
}>();

const display = ref('');
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<InventoryDto | null>(null);
const modelValue = defineModel<number | null>();

const getUnitLabel = (inventory: InventoryDto | null) => {
  if (!inventory?.material?.baseUnit) return '';
  return bizDictionary.MaterialUnit.findLabel(inventory.material.baseUnit);
};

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
    const inventory = await inventoryApi.getById(id);
    if (inventory) select(inventory);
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

const search = async (queryString: string, cb: (list: InventoryDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    const query: any = {
      materialName: queryString.trim(),
      page: 1,
      size: 20
    };
    if (props.materialId) {
      query.materialId = props.materialId;
    }
    const res = await inventoryApi.queryInventoryMaterial(query, {page: 1, size: 20});
    cb(res?.items ?? []);
  } catch {
    cb([]);
  } finally {
    loading.value = false;
  }
};

const select = (inventory: InventoryDto | null) => {
  if (!inventory?.id) {
    clear();
    return;
  }
  modelValue.value = inventory.id;
  selected.value = inventory;
  const article = inventory.material?.invoiceName || inventory.material?.internalArticle || inventory.material?.supplierArticle || '库存';
  display.value = `${article} #${inventory.id} (可用：${inventory.availableQty})`;
  emits('select', inventory);
};

const handleSelectItem = (item: InventoryDto) => select(item);

const debouncedLoad = useDebounceFn(load, 300);

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) debouncedLoad(newId!);
}, {immediate: true});
</script>
