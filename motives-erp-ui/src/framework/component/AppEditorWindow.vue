<template>
  <app-window :width="width" append-to-body :height="height" v-model="editor.isVisible" @close="doClose" destroy-on-close>
    <template #title>
      <div class="flex space-x-1 items-center">
        <app-icon :icon="Edit" size="1em" />
        <span>{{ props.title }}</span>
        <span v-if="editor.isCreate" class="text-red-500 font-bold">(新)</span>
        <span v-if="editor.data?.id" class="text-gray-500 font-bold">#{{ editor.data.id }}</span>
      </div>
    </template>
    <template #default>
      <slot name="default" />
    </template>
    <template #footer>
      <slot name="footer" />
    </template>
  </app-window>
</template>

<script lang="ts" setup>
import { Edit } from '@element-plus/icons-vue';
import AppIcon from '@/framework/component/AppIcon.vue';
import type { UseDataEditor } from '@/framework/util/useDataEditor.ts';
import AppWindow from '@/framework/component/AppWindow.vue';

declare type Props = {
  title?: string;
  width?: string;
  height?: string;
  shortcuts?: boolean;
  editor: UseDataEditor<any>;
  showLogs?: boolean;
  autoFocus?: boolean;
  debounceMs?: number;
};

const props = withDefaults(defineProps<Props>(), {
  width: '90%',
  height: '90%',
  showLogs: true,
  autoFocus: true,
  debounceMs: 300,
});

const emits = defineEmits(['close']);

const editor = props.editor;

const doClose = () => {
  editor.close();
  emits('close');
};
</script>
