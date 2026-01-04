import {ref} from "vue";
import supplierApi from "@/application/api/supplierApi.ts";
import type SupplierDto from "@/application/model/dto/SupplierDto.ts";
import {useThrottleFn} from "@vueuse/core"
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

const items = ref<SupplierDto[]>([])
const loading = ref(false)

export default function useSupplierList() {

  const load = async (force: boolean = false) => {
    if (!force && (loading.value || items.value.length > 0)) {
      return
    }
    try {
      loading.value = true
      const result = await supplierApi.list({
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
