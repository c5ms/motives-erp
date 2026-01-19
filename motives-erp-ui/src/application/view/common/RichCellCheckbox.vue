<script lang="ts" setup>
import {computed} from "vue";
import {Check} from "@icon-park/vue-next";

const emits = defineEmits<{
  (e: 'update:modelValue', value: boolean): void;
  (e: 'change', value: boolean): void;
}>()

const props = withDefaults(
  defineProps<{
    modelValue?: boolean;
    isEditing?: boolean;
    disabled?: boolean;
    label?: string;
    size?: 'default' | 'large';
  }>(),
  {
    modelValue: false,
    isEditing: false,
    disabled: false,
    label: undefined,
    size: 'large'
  }
)

const isClickable = computed(() => {
  return props.isEditing && !props.disabled;
})

const handleClick = () => {
  if (!isClickable.value) {
    return;
  }
  const newValue = !props.modelValue;
  emits('update:modelValue', newValue);
  emits('change', newValue);
}

const boxSize = computed(() => {
  return props.size === 'large' ? '24px' : '20px';
})

const iconSize = computed(() => {
  return props.size === 'large' ? '16px' : '14px';
})

</script>

<template>
  <div class="size-full flex items-center justify-center gap-2">
    <div
        :class="[
          'relative flex items-center justify-center flex-shrink-0 rounded-md border-2 transition-all duration-200 shadow-sm',
          {
            'bg-blue-500 border-blue-500 shadow-blue-500/30': modelValue && !(disabled || !isEditing),
            'bg-white border-gray-300': !modelValue && !(disabled || !isEditing),
            'bg-gray-100 border-gray-300 opacity-60 cursor-not-allowed': disabled || !isEditing,
            'bg-gray-400 border-gray-400': modelValue && (disabled || !isEditing),
            'cursor-pointer hover:border-blue-500 hover:shadow-md hover:scale-105': isClickable && !modelValue,
            'cursor-pointer hover:shadow-lg hover:scale-105': isClickable && modelValue
          }
        ]"
        :style="{ width: boxSize, height: boxSize }"
        @click="handleClick">
      <div v-if="modelValue" class="checkbox-icon animate-checkmark">
        <Check :size="iconSize" :theme="'filled'" :fill="'#fff'"/>
      </div>
    </div>
    <span v-if="label" 
          :class="[
            'text-sm font-medium select-none',
            {
              'text-blue-500 font-semibold': modelValue && !(disabled || !isEditing),
              'text-gray-600': !modelValue && !(disabled || !isEditing),
              'text-gray-400': disabled || !isEditing
            }
          ]">
      {{ label }}
    </span>
  </div>
</template>

<style>
@reference "tailwindcss";

@keyframes checkmark {
  0% {
    transform: scale(0);
    opacity: 0;
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

.animate-checkmark {
  animation: checkmark 0.2s ease-in-out;
}
</style>
