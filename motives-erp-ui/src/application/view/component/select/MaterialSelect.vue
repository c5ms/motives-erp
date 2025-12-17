<template>
  <el-select v-model="input"
             filterable
             clearable
             placeholder="请选择物料"
             :disabled="disabled"
             :loading="loading"
             @change="onSelect"
             @focus="load()"
             default-first-option
             :empty-values="[null, undefined]"
             :value-on-clear="null">
    <template #header>
      <el-button type="primary" :icon="Refresh" @click="load(true)">刷新</el-button>
    </template>
    <el-option v-for="item in filteredItems"
               :key="item.id"
               :value="item.id"
               :label="item.name">
      <div class="flex justify-between items-center min-w-50">
        <div>{{ item.name }}</div>
        <div>
          <app-dict-render v-if="props.category === MaterialCategory.FABRIC.name" :dictionary="bizDictionary.FabricType" :value="item.subcategory" plain/>
          <app-dict-render v-if="props.category === MaterialCategory.ACCESSORY.name" :dictionary="bizDictionary.AccessoryType" :value="item.subcategory" plain/>
        </div>
      </div>
    </el-option>
  </el-select>
</template>

<script setup lang="ts">
import useMaterialList from "@/application/view/component/select/store/MaterialList.ts"
import {computed, onMounted, watch} from "vue";
import {Refresh} from "@icon-park/vue-next";
import {get} from "@vueuse/core";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";

const props = defineProps<{
  disabled?: boolean
  category?: string
}>()

const emits = defineEmits(['change'])
const input = defineModel<any>()
const {load, items, loading} = useMaterialList(props.category)

const filteredItems = computed(() => items.value.filter(item => item.category === props.category))

const onSelect = (value: any) => {
  input.value = value
  const dto = items.value.filter(item => item.id === value)[0]!
  emits('change', get(dto))
}

watch(() => props.category, () => {
  input.value = null
})

onMounted(() => load())
</script>

