<template>
  <div class="flex items-center gap-2 w-full">
    <el-input v-model="displayText"
              :disabled="disabled===true?true:undefined"
              class="flex-1" clearable placeholder="请选择物料" readonly @dblclick.stop.prevent="showSelectWindow = true">
      <template #suffix>
        <el-icon v-if="loading" class="is-loading">
          <Loading/>
        </el-icon>
        <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
        <el-button v-if="modelValue" :disabled="disabled" :icon="Clear" link @click="handleClear"/>
      </template>
    </el-input>

    <material-select-window v-model="showSelectWindow" :category="category" :supplier-id="supplierId" :customer-id="customerId" @change="handleSelectMaterial"/>
  </div>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Clear, Loading, Search} from "@icon-park/vue-next";
import MaterialSelectWindow from "@/application/view/support/select/MaterialSelectWindow.vue";
import materialApi from "@/application/api/materialApi.ts";
import type MaterialDto from "@/application/model/dto/MaterialDto";
import {useDebounceFn} from "@vueuse/core";

defineProps<{
  disabled?: boolean
  category?: string
  supplierId?: number
  customerId?: number
}>()

const emits = defineEmits<{
  'update:modelValue': [id: number | null]
  select: [material: MaterialDto | null]
}>()

const modelValue = defineModel<number | null>()

const displayText = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const currentMaterial = ref<MaterialDto | null>(null)

const loadMaterial = async (id: number | null) => {
  if (!id) {
    displayText.value = ''
    currentMaterial.value = null
    emits('select', null)
    return
  }

  if (loading.value) {
    return
  }

  loading.value = true
  try {
    const material = await materialApi.getById(id)
    if (material) {
      currentMaterial.value = material
      displayText.value = material.internalArticle || material.supplierArticle || material.code || ''
      emits('select', material)
    } else {
      displayText.value = ''
      currentMaterial.value = null
      emits('select', null)
    }
  } catch (e) {
    displayText.value = ''
    currentMaterial.value = null
    emits('select', null)
  } finally {
    loading.value = false
  }
}

const debouncedLoadMaterial = useDebounceFn(loadMaterial, 300)

const handleSelectMaterial = (material: MaterialDto | null) => {
  if (material?.id) {
    modelValue.value = material.id
    currentMaterial.value = material
    displayText.value = material.supplierArticle || material.internalArticle || ''
      emits('select', material)
  } else {
    handleClear()
  }
}

const handleClear = () => {
  modelValue.value = null
  displayText.value = ''
  currentMaterial.value = null
  emits('select', null)
}

watch(modelValue, (newId) => {
  if (newId !== currentMaterial.value?.id) {
    debouncedLoadMaterial(newId!)
  }
}, {immediate: true})
</script>
