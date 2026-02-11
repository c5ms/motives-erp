<template>
  <el-autocomplete
    v-model="display"
    :debounce="300"
    :disabled="disabled === true ? true : undefined"
    :fetch-suggestions="search"
    :trigger-on-focus="false"
    :append-to="body"
    highlight-first-item
    clearable
    placeholder="请选择货代公司"
    @clear="clear"
    @dblclick.stop.prevent="showSelectWindow = true"
    @select="select"
  >
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.shortName || item.name }}</span>
        <span v-if="item.name" class="ml-1 text-sm text-gray-400">({{ item.name }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <forwarder-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue";
import { Search } from "@icon-park/vue-next";
import ForwarderSelectWindow from "@/application/view/support/select/ForwarderSelectWindow.vue";
import forwarderApi from "@/application/api/forwarderApi.ts";
import type ForwarderDto from "@/application/model/dto/ForwarderDto.ts";
import { useDebounceFn } from "@vueuse/core";

defineProps<{
  disabled?: boolean;
}>();

const body = window.document.body;

const emits = defineEmits<{
  select: [forwarder: ForwarderDto | null];
}>();

const display = ref("");
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<ForwarderDto | null>(null);
const modelValue = defineModel<number | null>();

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
    const company = await forwarderApi.getById(id);
    if (company) select(company);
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

const search = async (queryString: string, cb: (list: ForwarderDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    const res = await forwarderApi.query(
      { name: queryString.trim() },
      { page: 0, size: 30 }
    );
    const list = res?.items ?? [];
    cb(list);
  } catch {
    cb([]);
  } finally {
    loading.value = false;
  }
};

const select = (company: ForwarderDto | null) => {
  if (!company?.id) {
    clear();
    return;
  }
  modelValue.value = company.id;
  selected.value = company;
  display.value =
    company.shortName && company.name
      ? `${company.shortName}(${company.name})`
      : company.shortName || company.name || "";
  emits("select", company);
};

const debouncedLoad = useDebounceFn(load, 300);

watch(
  modelValue,
  (newId) => {
    if (newId !== selected.value?.id) debouncedLoad(newId!);
  },
  { immediate: true }
);
</script>
