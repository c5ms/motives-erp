<template>
  <div :class="{ 'rich-cell-box': border }">
    <div class="font-semibold flex space-x-2 items-center">
      <div class="grow space-x-1">
        <app-tag v-if="showBizType" plain>加工厂</app-tag>
        <span>{{ props.factory?.shortName }}</span>
        <app-dict-render 
          v-if="showRegion && factory?.isOversea !== undefined" 
          :dictionary="SysDictionary.Region" 
          :value="factory.isOversea ? 'OVERSEAS' : 'DOMESTIC'" 
        />
      </div>
      <el-button v-if="selectable" :icon="Search" link type="primary" @click="openSelect" />
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.factory?.code }}</span>
    </div>
    <factory-select-window v-model="showSelectWindow" @change="handleSelect" />
  </div>
</template>

<script lang="ts" setup>
import type { FactoryDto } from '@/application/model/dto/FactoryDto';
import AppTag from '@/framework/component/AppTag.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { Search } from '@element-plus/icons-vue';
import FactorySelectWindow from '@/application/view/support/select/FactorySelectWindow.vue';
import { ref } from 'vue';

const props = defineProps<{
  factory?: Partial<FactoryDto>;
  border?: boolean;
  showBizType?: boolean;
  selectable?: boolean;
  showRegion?: boolean;
}>();

const emits = defineEmits<{
  select: [factory: FactoryDto | null];
}>();

const showSelectWindow = ref(false);

const openSelect = () => {
  showSelectWindow.value = true;
};

const handleSelect = (factory: FactoryDto | null) => {
  emits('select', factory);
};
</script>
