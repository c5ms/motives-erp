import {shallowRef} from 'vue'
import {useDebounce} from "@vueuse/core";

export interface UseLoadingReturn {
  isLoading: boolean
  startLoading: () => void
  finishLoading: () => void
}

export function useLoading(initialValue = false): UseLoadingReturn {
  const isLoading = shallowRef(initialValue)
  const _isLoading = useDebounce(isLoading, 150)

  const startLoading = () => {
    isLoading.value = true
  }

  const finishLoading = () => {
    isLoading.value = false
  }

  return {
    get isLoading() {
      return _isLoading.value;
    },
    startLoading,
    finishLoading
  }
}
