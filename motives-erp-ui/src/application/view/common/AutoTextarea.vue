<template>
  <textarea
    ref="textareaRef"
    :value="modelValue"
    :placeholder="placeholder"
    :disabled="disabled"
    :readonly="readonly"
    :maxlength="maxlength"
    :class="[
      'auto-textarea',
      {
        'auto-textarea--disabled': disabled,
        'auto-textarea--readonly': readonly,
      }
    ]"
    :style="textareaStyle"
    @input="handleInput"
    @focus="handleFocus"
    @blur="handleBlur"
    @keydown="handleKeydown"
  />
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted } from 'vue';

interface Props {
  modelValue?: string | number | null;
  placeholder?: string;
  disabled?: boolean;
  readonly?: boolean;
  maxlength?: number;
  rows?: number;
  minRows?: number;
  maxRows?: number;
  autosize?: boolean | { minRows?: number; maxRows?: number };
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  placeholder: '',
  disabled: false,
  readonly: false,
  maxlength: undefined,
  rows: 3,
  minRows: undefined,
  maxRows: undefined,
  autosize: true,
});

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void;
  (e: 'input', value: string): void;
  (e: 'focus', event: FocusEvent): void;
  (e: 'blur', event: FocusEvent): void;
  (e: 'keydown', event: KeyboardEvent): void;
}>();

const textareaRef = ref<HTMLTextAreaElement>();
const textareaHeight = ref<number>(0);

const computedAutosize = computed(() => {
  if (typeof props.autosize === 'object') {
    return {
      minRows: props.autosize.minRows ?? props.minRows ?? props.rows ?? 2,
      maxRows: props.autosize.maxRows ?? props.maxRows,
    };
  }
  if (props.autosize) {
    return {
      minRows: props.minRows ?? props.rows ?? 2,
      maxRows: props.maxRows,
    };
  }
  return null;
});

const textareaStyle = computed(() => {
  const styles: Record<string, string> = {
    resize: 'none',
    overflow: 'hidden',
  };

  if (computedAutosize.value) {
    // 自动调整高度模式
    if (textareaHeight.value > 0) {
      styles.height = `${textareaHeight.value}px`;
    } else {
      // 初始高度
      const minHeight = computedAutosize.value.minRows * 24; // 每行约24px
      styles.height = `${minHeight}px`;
    }
  } else {
    // 固定行数模式
    const fixedHeight = props.rows * 24;
    styles.height = `${fixedHeight}px`;
    styles.overflowY = 'auto';
  }

  return styles;
});

const adjustHeight = async () => {
  if (!textareaRef.value || !computedAutosize.value) {
    return;
  }

  await nextTick();

  const el = textareaRef.value;
  
  // 保存当前滚动位置
  const scrollTop = el.scrollTop;
  
  // 重置高度以获取准确的 scrollHeight
  el.style.height = 'auto';
  
  // 计算新高度
  const scrollHeight = el.scrollHeight;
  const lineHeight = 24; // 每行约24px
  const minHeight = computedAutosize.value.minRows * lineHeight;
  const maxHeight = computedAutosize.value.maxRows 
    ? computedAutosize.value.maxRows * lineHeight 
    : Infinity;
  
  const newHeight = Math.min(Math.max(scrollHeight, minHeight), maxHeight);
  
  // 设置新高度
  el.style.height = `${newHeight}px`;
  textareaHeight.value = newHeight;
  
  // 恢复滚动位置
  el.scrollTop = scrollTop;
};

const handleInput = (event: Event) => {
  const el = event.target as HTMLTextAreaElement;
  const value = el.value;
  
  emit('update:modelValue', value);
  emit('input', value);
  
  // 调整高度
  adjustHeight();
};

const handleFocus = (event: FocusEvent) => {
  emit('focus', event);
  // 聚焦时也调整一次高度，确保正确显示
  nextTick(() => adjustHeight());
};

const handleBlur = (event: FocusEvent) => {
  emit('blur', event);
};

const handleKeydown = (event: KeyboardEvent) => {
  emit('keydown', event);
  
  // Enter 键按下时，延迟调整高度（等待内容更新）
  if (event.key === 'Enter' && !event.ctrlKey && !event.metaKey) {
    nextTick(() => adjustHeight());
  }
  
  // Ctrl+Enter 或 Esc 键由父组件处理
  if (event.key === 'Enter' && (event.ctrlKey || event.metaKey)) {
    // 不阻止默认行为，让父组件处理
  }
  
  if (event.key === 'Escape') {
    // 不阻止默认行为，让父组件处理
  }
};

// Watch modelValue 变化，同步调整高度
watch(() => props.modelValue, async (newVal) => {
  if (textareaRef.value) {
    await nextTick();
    adjustHeight();
  }
}, { immediate: false });

// 组件挂载时调整高度
onMounted(() => {
  if (props.modelValue) {
    nextTick(() => adjustHeight());
  }
});

// 暴露方法
defineExpose({
  focus: () => {
    textareaRef.value?.focus();
  },
  blur: () => {
    textareaRef.value?.blur();
  },
  adjustHeight,
});
</script>

<style scoped lang="scss">
.auto-textarea {
  @apply w-full px-2 py-1 text-sm;
  @apply bg-yellow-50 border border-yellow-300 rounded;
  @apply outline-none;
  @apply focus:border-yellow-400 focus:ring-1 focus:ring-yellow-200;
  @apply transition-colors;
  @apply font-sans;
  @apply leading-6;

  &::placeholder {
    @apply text-gray-400;
  }

  &--disabled {
    @apply bg-gray-100 cursor-not-allowed opacity-60;
    @apply line-through text-gray-300;
    @apply border-gray-200;
  }

  &--readonly {
    @apply bg-transparent border-transparent cursor-default;
    @apply focus:ring-0 focus:border-transparent;
  }

  // 滚动条样式（当内容超出最大高度时）
  &:not([style*="overflow: hidden"]) {
    &::-webkit-scrollbar {
      @apply w-2;
    }

    &::-webkit-scrollbar-track {
      @apply bg-gray-100 rounded;
    }

    &::-webkit-scrollbar-thumb {
      @apply bg-gray-300 rounded;
      
      &:hover {
        @apply bg-gray-400;
      }
    }
  }
}
</style>
