import {ref} from "vue";
import factoryApi from "@/application/api/factoryApi.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto.ts";
import {useThrottleFn} from "@vueuse/core"
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

const items = ref<FactoryDto[]>([])
const loading = ref(false)

export default function useFactoryList() {

  const load = async (force: boolean = false) => {
    if (!force && (loading.value || items.value.length > 0)) {
      return
    }
    try {
      loading.value = true
      const result = await factoryApi.list({
        status: PartnerStatus.ENABLED.name,
      })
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
