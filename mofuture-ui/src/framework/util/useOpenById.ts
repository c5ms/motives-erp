import {useRouteQuery} from "@vueuse/router";
import {onMounted, watch} from "vue";

declare interface UseRouteIdOption {
  onBackFn?: () => void;
}

export function useOpenById(option: UseRouteIdOption = {}) {
  const id = useRouteQuery<number | undefined>('id', undefined, {mode: 'push', transform: (value) => parseInt(value + "")})

  const openById = (aId: number | string | undefined) => {
    if (!!aId) {
      id.value = parseInt(aId! + "")
    } else {
      id.value = undefined
    }
  }
  const backToList = () => {
    id.value = undefined
  }

  watch(id, (id) => {
    option.onBackFn?.()
  }, {immediate: true})


  onMounted(() => {
    if (!id.value) {
      option.onBackFn?.()
    }
  })

  return {
    id,
    openById,
    backToList,
    onBackToList: (fn: () => void) => {
      option.onBackFn = fn
    }
  }

}
