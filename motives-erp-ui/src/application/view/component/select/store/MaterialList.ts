import {ref} from "vue";
import materialApi, {type MaterialDto, type MaterialQuery} from "@/application/api/materialApi.ts";
import {MaterialStatus, MaterialCategory} from "@/application/common/enums.ts";
import {useThrottleFn} from "@vueuse/core"

const items = ref<MaterialDto[]>([])
const loading = ref(false)

export default function useMaterialList(category?: MaterialCategory) {

  const load = async (force: boolean = false) => {
    if (!force && (loading.value || items.value.length > 0)) {
      return
    }
    try {
      loading.value = true
      const query: MaterialQuery = {
        status: MaterialStatus.ENABLED,
      }
      if (category) {
        query.category = category
      }
      const result = await materialApi.list(query)
      items.value = result || []
    } finally {
      loading.value = false
    }
  }

  return {
    load: useThrottleFn(load),
    items,
    loading
  }
}

