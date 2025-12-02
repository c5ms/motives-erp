import {ref} from "vue";
import quotationApi from "@/application/api/quotationApi.ts";
import type {QuotationDto} from "@/application/model/dto/QuotationDto";
import {useThrottleFn} from "@vueuse/core"

const items = ref<QuotationDto[]>([])
const loading = ref(false)

export default function useQuotationList() {

  const load = async (force: boolean = false, params?: {customerId?: number, styleNo?: string}) => {
    if (!force && loading.value) {
      return
    }
    try {
      loading.value = true
      if (!params?.customerId || !params?.styleNo) {
        items.value = []
        loading.value = false
        return
      }
      const queryParams: any = {
        customerId: params.customerId,
        styleNo: params.styleNo
      }
      const result = await quotationApi.list(queryParams)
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

