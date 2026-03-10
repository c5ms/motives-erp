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
                   placeholder="请选择采购合同"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select"
  >
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.no || '-' }}</span>
        <span v-if="item.supplier?.shortName" class="text-gray-400 text-sm ml-1">({{ item.supplier.shortName }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <material-purchase-contract-select-window v-model="showSelectWindow" :effective-only="effectiveOnly" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Search} from "@element-plus/icons-vue";
import MaterialPurchaseContractSelectWindow from "@/application/view/support/select/MaterialPurchaseContractSelectWindow.vue";
import materialPurchaseContractApi from "@/application/api/materialPurchaseContractApi.ts";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto";
import {useDebounceFn} from "@vueuse/core";

const props = withDefaults(defineProps<{
  disabled?: boolean;
  effectiveOnly?: boolean;
}>(), {
  effectiveOnly: true
});

const body = window.document.body;

const emits = defineEmits<{
  select: [contract: MaterialPurchaseContractDto | null]
}>();

const display = ref('');
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<MaterialPurchaseContractDto | null>(null);
const modelValue = defineModel<string | null>();

const load = async (contractNo: string | null) => {
  if (!contractNo?.trim()) {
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
    const res = await materialPurchaseContractApi.search(contractNo.trim());
    let list = res?.items ?? [];
    if (props.effectiveOnly) list = list.filter(c => c.status === 'EFFECTIVE');
    const contract = list.find(c => (c.no ?? '') === contractNo) ?? list[0];
    if (contract) {
      select(contract);
    } else {
      display.value = contractNo;
      selected.value = null;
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

const search = async (queryString: string, cb: (list: MaterialPurchaseContractDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    const res = await materialPurchaseContractApi.search(queryString.trim());
    const list = res?.items ?? [];
    const filtered = props.effectiveOnly ? list.filter(c => c.status === 'EFFECTIVE') : list;
    cb(filtered);
  } catch {
    cb([]);
  } finally {
    loading.value = false;
  }
};

const select = (contract: MaterialPurchaseContractDto | null) => {
  if (!contract?.no) {
    clear();
    return;
  }
  modelValue.value = contract.no;
  selected.value = contract;
  display.value = `${contract.no || ''} - ${contract.supplier?.shortName || ''}`.trim();
  emits('select', contract);
};

const debouncedLoad = useDebounceFn(load, 300);

watch(modelValue, (newNo) => {
  if (newNo !== selected.value?.no) {
    debouncedLoad(newNo ?? null);
  }
}, {immediate: true});
</script>
