import type {Ref} from "vue";
import {onUnmounted} from 'vue';

/**
 * 处理元素获取焦点时自动选择全部内容的Hook
 * @param elementRef - 元素的引用（可选）
 * @param delay - 延迟选择的毫秒数，默认0
 * @returns 处理焦点事件的函数
 */
export function useAutoSelectOnFocus(
  elementRef?: Ref<HTMLElement | null | undefined>,
  delay: number = 0
) {
  // 处理焦点事件的函数
  const handleFocus = (event: FocusEvent) => {
    // 获取事件目标元素
    const target = event.target as HTMLInputElement | HTMLTextAreaElement | null;

    if (target && 'select' in target) {
      // 使用setTimeout处理潜在的渲染延迟问题
      const timer = setTimeout(() => {
        target.select();
      }, delay);

      // 清理定时器
      const cleanup = () => {
        clearTimeout(timer);
        target.removeEventListener('blur', cleanup);
      };

      // 失焦时清理
      target.addEventListener('blur', cleanup);
    }
  };

  // 如果提供了元素引用，自动绑定事件
  if (elementRef) {
    const setupAutoSelect = () => {
      if (elementRef.value) {
        elementRef.value.addEventListener('focus', handleFocus);
      }
    };

    // 初始化绑定
    setupAutoSelect();

    // 组件卸载时清理事件监听
    onUnmounted(() => {
      if (elementRef.value) {
        elementRef.value.removeEventListener('focus', handleFocus);
      }
    });
  }

  return {handleFocus};
}
