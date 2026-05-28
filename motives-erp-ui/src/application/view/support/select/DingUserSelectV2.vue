<template>
  <el-autocomplete
    v-model="display"
    v-bind="$attrs"
    :debounce="300"
    :disabled="disabled === true ? true : undefined"
    :fetch-suggestions="search"
    :trigger-on-focus="false"
    :append-to="body"
    highlight-first-item
    @clear="clear"
    @select="select"
  >
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.name || '-' }}</span>
        <span v-if="item.departmentName" class="text-gray-400 text-sm ml-1">({{ item.departmentName }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true" />
    </template>
  </el-autocomplete>

  <ding-user-select-window v-model="showSelectWindow" @change="select" />
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Search } from '@element-plus/icons-vue';
import DingUserSelectWindow from '@/application/view/support/select/DingUserSelectWindow.vue';
import dingUserApi from '@/application/api/dingUserApi.ts';
import type { DingUserDto } from '@/application/model/dto/DingUserDto';
import { useDebounceFn } from '@vueuse/core';

defineOptions({
  inheritAttrs: false,
});

defineProps<{
  disabled?: boolean;
}>();

const body = window.document.body;

const emits = defineEmits<{
  select: [user: DingUserDto | null];
}>();

const display = ref('');
const loading = ref(false);
const showSelectWindow = ref(false);
const selected = ref<DingUserDto | null>(null);
const modelValue = defineModel<number | null>();

const load = async (id: number | null) => {
  if (!id) {
    display.value = '';
    selected.value = null;
    return;
  }

  if (loading.value) {
    return;
  }

  loading.value = true;
  try {
    const user = await dingUserApi.getById(id);
    if (user) {
      select(user);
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

const search = async (queryString: string, cb: (list: DingUserDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([]);
    return;
  }
  try {
    loading.value = true;
    const list = await dingUserApi.searchUser({ name: queryString.trim() });
    cb(list ?? []);
  } catch {
    cb([]);
  } finally {
    loading.value = false;
  }
};

const select = (user: DingUserDto | null) => {
  if (!user?.id) {
    clear();
    return;
  }
  modelValue.value = user.id;
  selected.value = user;
  display.value = `${user.name}${user.departmentName ? ` (${user.departmentName})` : ''}`;
  emits('select', user);
};

const debouncedLoadUser = useDebounceFn(load, 300);

watch(
  modelValue,
  newId => {
    if (newId !== selected.value?.id) {
      debouncedLoadUser(newId!);
    }
  },
  { immediate: true },
);
</script>