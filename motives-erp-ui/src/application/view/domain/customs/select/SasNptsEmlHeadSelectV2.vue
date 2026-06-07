<template>
  <el-input v-model="display" v-bind="$attrs" :disabled="disabled === true ? true : undefined" @clear="clear" @dblclick.stop.prevent="showSelectWindow = true">
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true" />
    </template>
  </el-input>

  <sas-npts-eml-head-select-window v-model="showSelectWindow" @change="select" />
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Search } from '@element-plus/icons-vue';
import sasNptsEmlApi from '@/application/api/sasNptsEmlApi.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import SasNptsEmlHeadSelectWindow from '@/application/view/domain/customs/select/SasNptsEmlHeadSelectWindow.vue';
import { useDebounceFn } from '@vueuse/core';

defineOptions({
  inheritAttrs: false,
});

defineProps<{
  disabled?: boolean;
}>();

const emits = defineEmits<{
  select: [handbook: SasNptsEmlHeadDto | null];
}>();

const display = ref('');
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<SasNptsEmlHeadDto | null>(null);
const modelValue = defineModel<number | null>();

const buildDisplay = (dto: SasNptsEmlHeadDto) => {
  // 优先展示手册编号，其次展示收发货企业名称
  return dto.emlNo || dto.rcvgdEtpsNm || `手册 #${dto.id}`;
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
    const handbook = await sasNptsEmlApi.getById(id);
    if (handbook) {
      select(handbook);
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

const select = (handbook: SasNptsEmlHeadDto | null) => {
  if (!handbook?.id) {
    clear();
    return;
  }
  modelValue.value = handbook.id;
  selected.value = handbook;
  display.value = buildDisplay(handbook);
  emits('select', handbook);
};

const debouncedLoad = useDebounceFn(load, 300);

watch(
  modelValue,
  newId => {
    if (newId !== selected.value?.id) {
      debouncedLoad(newId!);
    }
  },
  { immediate: true },
);
</script>
