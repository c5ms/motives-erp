import {ref} from "vue";
import customerApi from "@/application/api/customerApi.ts";
import type {CustomerDto} from "@/application/model/dto/CustomerDto";
import {useThrottleFn} from "@vueuse/core"
import SysEnums from "@/application/model/SysDictionary.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

const items = ref<CustomerDto[]>([])
const loading = ref(false)

export default function useCustomerList() {

  const load = async (force: boolean = false) => {
    if (!force && (loading.value || items.value.length > 0)) {
      return
    }
    try {
      loading.value = true
      const result = await customerApi.list({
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

