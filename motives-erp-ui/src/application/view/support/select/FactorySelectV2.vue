<template>
  <div class="flex items-center gap-2 w-full">
    <el-input v-model="displayText" :disabled="disabled" class="flex-1" clearable placeholder="请选择加工厂" readonly>
      <template #suffix>
        <el-icon v-if="loading" class="is-loading">
          <Loading/>
        </el-icon>
        <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
        <el-button v-if="modelValue" :disabled="disabled" :icon="Clear" link @click="handleClear"/>
      </template>
    </el-input>

    <factory-select-window v-model="showSelectWindow" @change="handleSelectFactory"/>
  </div>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Clear, Loading, Search} from "@icon-park/vue-next";
import FactorySelectWindow from "@/application/view/support/select/FactorySelectWindow.vue";
import factoryApi from "@/application/api/factoryApi.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto";
import {useDebounceFn} from "@vueuse/core";

defineProps<{
  disabled?: boolean
}>()

const emits = defineEmits<{
  'update:modelValue': [id: number | null]
  select: [factory: FactoryDto | null]
}>()

const modelValue = defineModel<number | null>()

const displayText = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const currentFactory = ref<FactoryDto | null>(null)

const loadFactory = async (id: number | null) => {
  if (!id) {
    displayText.value = ''
    currentFactory.value = null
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
      currentFactory.value = factory
      displayText.value = `${factory.shortName || factory.name}`
      emits('select', factory)
    } else {
      displayText.value = ''
      currentFactory.value = null
      emits('select', null)
    }
  } catch (e) {
    displayText.value = ''
    currentFactory.value = null
    emits('select', null)
  } finally {
    loading.value = false
  }
}

const debouncedLoadFactory = useDebounceFn(loadFactory, 300)

const handleSelectFactory = (factory: FactoryDto | null) => {
  if (factory?.id) {
    modelValue.value = factory.id
    currentFactory.value = factory
    displayText.value = `${factory.shortName || factory.name}`
    emits('select', factory)
  } else {
    handleClear()
  }
}

const handleClear = () => {
  modelValue.value = null
  displayText.value = ''
  currentFactory.value = null
  emits('select', null)
}

watch(modelValue, (newId) => {
  if (newId !== currentFactory.value?.id) {
    debouncedLoadFactory(newId!)
  }
}, {immediate: true})
</script>
