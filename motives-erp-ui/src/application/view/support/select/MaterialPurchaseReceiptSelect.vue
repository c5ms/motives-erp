<template>
  <el-autocomplete v-model="display"
                   :debounce="300"
                   :disabled="disabled === true ? true : undefined"
                   :fetch-suggestions="search"
                   :trigger-on-focus="false"
                   :append-to="body"
                   highlight-first-item
                   clearable
                   @clear="clear"
                   placeholder="请选择结算单"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select"
  >
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.no || '-' }}</span>
        <span v-if="item.supplier?.shortName" class="text-gray-400 text-sm ml-1">({{ item.supplier.shortName }})</span>
        <span v-if="item.receiveDate" class="text-gray-400 text-sm ml-1">{{ item.receiveDate }}</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <material-purchase-receipt-select-window v-model="showSelectWindow" :effective-only="effectiveOnly" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Search} from "@element-plus/icons-vue";
import MaterialPurchaseReceiptSelectWindow from "@/application/view/support/select/MaterialPurchaseReceiptSelectWindow.vue";
import materialPurchaseReceiptApi from "@/application/api/materialPurchaseReceiptApi.ts";
import type {MaterialPurchaseReceiptDto} from "@/application/model/dto/MaterialPurchaseReceiptDto";
import {useDebounceFn} from "@vueuse/core";

const props = withDefaults(defineProps<{
  disabled?: boolean;
  effectiveOnly?: boolean;
}>(), {
  effectiveOnly: true
});

const body = window.document.body;

const emits = defineEmits<{
  select: [receipt: MaterialPurchaseReceiptDto | null]
}>();

const display = ref('');
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<MaterialPurchaseReceiptDto | null>(null);
const modelValue = defineModel<number | null>();

const load = async (id: number | null) => {
  if (!id) {
    display.value = '';
    selected.value = null;
    emits('select', null);
    return;
  }

  if (loading.value) {
    return;
  }

  loading.value = true;
  try {
    const receipt = await materialPurchaseReceiptApi.getById(id);
    select(receipt);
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

const search = async (queryString: string, cb: (list: MaterialPurchaseReceiptDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    const res = await materialPurchaseReceiptApi.search(queryString.trim());
    cb(res?.items ?? []);
  } catch {
    cb([]);
  } finally {
    loading.value = false;
  }
};

const select = (receipt: MaterialPurchaseReceiptDto | null) => {
  if (!receipt?.id) {
    clear();
    return;
  }
  modelValue.value = receipt.id;
  selected.value = receipt;
  display.value = `${receipt.no || ''} - ${receipt.supplier?.shortName || ''} - ${receipt.receiveDate || ''}`.trim();
  emits('select', receipt);
};

const debouncedLoadReceipt = useDebounceFn(load, 300);

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) {
    debouncedLoadReceipt(newId ?? null);
  }
}, {immediate: true});
</script>
