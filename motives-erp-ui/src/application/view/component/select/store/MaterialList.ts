import {computed, ref} from "vue";
import materialApi from "@/application/api/materialApi.ts";
import type {MaterialDto} from "@/application/model/dto/MaterialDto";
import type {MaterialQuery} from "@/application/model/query/MaterialQuery";
import {MaterialCategory, MaterialStatus} from "@/application/common/enums.ts";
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
      const result = await materialApi.list(query)
      items.value = result || []
    } finally {
      loading.value = false
    }
  }

  return {
    load: useThrottleFn(load),
    items: computed(() => items.value.filter(item => item.category === category)),
    loading
  }
}

