import {ref} from "vue";
import customerApi, {type Customer} from "@/application/api/customerApi.ts";
import {PartnerStatus} from "@/application/common/enums.ts";
import {useThrottleFn} from "@vueuse/core"

const items = ref<Customer[]>([])
const loading = ref(false)

export default function useCustomerList() {

  const load = async (force: boolean = false) => {
    if (!force && (loading.value || items.value.length > 0)) {
      return
    }
    try {
      loading.value = true
      const result = await customerApi.list({
        status: PartnerStatus.ENABLED,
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

