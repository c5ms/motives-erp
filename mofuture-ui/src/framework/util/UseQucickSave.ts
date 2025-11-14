import {useMagicKeys} from "@vueuse/core";
import {watch} from "vue";

export function useQuickSave(handler: () => void) {
  const {Ctrl_S} = useMagicKeys({
    passive: false,
    onEventFired(e) {
      if (e.ctrlKey && e.key === 's' && e.type === 'keydown')
        e.preventDefault()
    },
  })

  watch(Ctrl_S, (v) => {
    if (v) {
      handler();
    }
  })
}
