<template>
  <el-autocomplete v-model="display"
                   :debounce="300"
                   :disabled="disabled===true?true:undefined"
                   :fetch-suggestions="search"
                   :trigger-on-focus="false"
                   :append-to="body"
                   highlight-first-item
                   clearable
                   @clear="clear"
                   placeholder="请选择加工厂"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select">
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.shortName || item.name || '-' }}</span>
        <span v-if="item.name" class="text-gray-400 text-sm ml-1">({{ item.name }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <factory-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Search} from "@element-plus/icons-vue";
import FactorySelectWindow from "@/application/view/support/select/FactorySelectWindow.vue";
import factoryApi from "@/application/api/factoryApi.ts";
import type {FactoryDto} from "@/application/model/dto/FactoryDto";
import {useDebounceFn} from "@vueuse/core";

const props = defineProps<{
  disabled?: boolean
  factories?: FactoryDto[]
}>()

const body = window.document.body;

const emits = defineEmits<{
  select: [factory: FactoryDto | null]
}>()


const display = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const selected = ref<FactoryDto | null>(null)
const modelValue = defineModel<number | null>()

const load = async (id: number | null) => {
  if (!id) {
    display.value = ''
    selected.value = null
    emits('select', null)
    return
  }

  if (loading.value) {
    return
  }

  loading.value = true
  try {
    const factory = await factoryApi.getById(id)
    if (factory) {
      select(factory)
    } else {
      clear()
    }
  } finally {
    loading.value = false
  }
}

const clear = () => {
  modelValue.value = null
  selected.value = null
  display.value = ''
  emits('select', null)
}

const search = async (queryString: string, cb: (list: FactoryDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  try {
    loading.value = true
    let list: FactoryDto[]
    if (props.factories && props.factories.length > 0) {
      const keyword = queryString.trim().toLowerCase()
      list = props.factories.filter(f => 
        (f.shortName?.toLowerCase().includes(keyword) ?? false) ||
        (f.name?.toLowerCase().includes(keyword) ?? false) ||
        (f.code?.toLowerCase().includes(keyword) ?? false)
      )
    } else {
      const res = await factoryApi.search(queryString.trim())
      list = res?.items ?? []
    }
    cb(list)
  } catch {
    cb([])
  } finally {
    loading.value = false
  }
}

const select = (factory: FactoryDto | null) => {
  if (!factory?.id) {
    clear()
    return;
  }
  modelValue.value = factory.id
  selected.value = factory
  display.value = factory.shortName || factory.name || ''
  emits('select', factory)
}

const debouncedLoadFactory = useDebounceFn(load, 300)

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) {
    debouncedLoadFactory(newId!)
  }
}, {immediate: true})
</script>
