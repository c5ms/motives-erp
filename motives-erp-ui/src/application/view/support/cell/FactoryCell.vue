<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold flex space-x-2 items-center">
      <div class="grow space-x-1">
        <app-tag v-if="showBizType" plain>加工厂</app-tag>
        <span>{{ props.factory?.shortName }}</span>
      </div>
      <el-button v-if="selectable" type="primary" :icon="Search" link @click="openSelect"/>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.factory?.code }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.factory?.name }}</span>
    </div>
    <factory-select-window v-model="showSelectWindow" @change="handleSelect"/>
  </div>
</template>

<script lang="ts" setup>
import type { FactoryVo } from "@/application/model/vo/FactoryVo"
import type { FactoryDto } from "@/application/model/dto/FactoryDto"
import AppTag from "@/framework/component/AppTag.vue";
import {Search} from "@element-plus/icons-vue";
import FactorySelectWindow from "@/application/view/support/select/FactorySelectWindow.vue";
import {ref} from "vue";

const props = defineProps<{
  factory?: FactoryVo;
  border?: boolean;
  showBizType?: boolean;
  selectable?: boolean;
}>();

const emits = defineEmits<{
  select: [factory: FactoryDto | null]
}>();

const showSelectWindow = ref(false)

const openSelect = () => {
  showSelectWindow.value = true
}

const handleSelect = (factory: FactoryDto | null) => {
  emits('select', factory)
}
</script>

