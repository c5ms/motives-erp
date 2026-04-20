<template>
  <div ref="containerRef" :class="containerClass" :style="containerStyle"></div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch } from 'vue';

const props = withDefaults(
  defineProps<{
    content?: string;
    containerClass?: string;
    containerStyle?: string | Record<string, string>;
    mode?: 'open' | 'closed';
  }>(),
  {
    mode: 'closed',
  },
);

const emits = defineEmits<{
  loaded: [];
}>();

const containerRef = ref<HTMLDivElement>();
let shadowRoot: ShadowRoot | null = null;

const loadContent = () => {
  if (!containerRef.value) {
    return;
  }

  const htmlContent = props.content;

  if (!htmlContent) {
    if (shadowRoot) {
      shadowRoot.innerHTML = '';
    }
    return;
  }

  if (!shadowRoot) {
    shadowRoot = containerRef.value.attachShadow({ mode: props.mode });
  }
  shadowRoot.innerHTML = htmlContent;
  emits('loaded');
};

watch(
  () => props.content,
  () => {
    loadContent();
  },
  { immediate: false },
);

onMounted(() => {
  loadContent();
});

onUnmounted(() => {
  shadowRoot = null;
});
</script>
