import {useTitle} from "@vueuse/core";

const useHtmlTitle = (subTitle?: string) => {
  const title = useTitle()
  const originalTitle = document.head.querySelector('meta[name=title]')?.getAttribute('content')

  const set = (subTitle?: string) => {
    if (!subTitle) {
      title.value = originalTitle
    }
    if (subTitle) {
      title.value = `${subTitle}`
    }
  }

  const reset = () => {
    title.value = originalTitle
  }

  if (subTitle) {
    set(subTitle)
  }

  return {
    original: originalTitle,
    set,
    reset
  }
}


export default useHtmlTitle
