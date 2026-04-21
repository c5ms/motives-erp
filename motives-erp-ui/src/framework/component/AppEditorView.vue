<template>
  <div class="flex flex-col size-full space-y-1 bg-white">
    <div v-if="$slots.buttons">
      <div class="bg-gray-50 border-b border-b-gray-200 p-1 flex justify-between items-center">
        <div>
          <slot name="title" />
        </div>
        <div>
          <slot name="buttons" />
        </div>
      </div>
    </div>

    <div class="grow">
      <el-skeleton :rows="6" :loading="props.editor.isReading" :throttle="150">
        <app-block @vue:mounted="onMountedForm" v-if="!props.editor.isReading">
          <div class="relative size-full overflow-auto">
            <slot name="default" />
          </div>
        </app-block>
      </el-skeleton>
    </div>
    <div>
      <app-state-bar :msg="props.editor.log" v-if="showLogs" />
    </div>
  </div>
</template>

<script lang="ts" setup>
import { type VNode } from 'vue';
import { UseDataEditor } from '@/framework/util/useDataEditor.ts';
import AppStateBar from '@/framework/component/AppStateBar.vue';
import AppBlock from '@/framework/component/AppBlock.vue';
import { useQuickSave } from '@/framework/util/UseQucickSave.ts';

declare type Props = {
  editor: UseDataEditor<any>;
  showLogs?: boolean;
  autoFocus?: boolean;
};

const props = withDefaults(defineProps<Props>(), {
  showLogs: false,
  autoFocus: true,
});

const emits = defineEmits(['ready', 'close', 'save']);

useQuickSave(() => doSave());

const onMountedForm = (node: VNode) => {
  setTimeout(() => {
    const inputs = node.el?.querySelectorAll('.el-input__inner, .el-select__input') as Array<HTMLInputElement>;
    for (let input of inputs) {
      if (!input.disabled) {
        input?.focus();
        break;
      }
    }
    onReady();
  }, 75);
};

const doSave = () => {
  emits('save');
};

const onReady = () => {
  emits('ready');
};
</script>
