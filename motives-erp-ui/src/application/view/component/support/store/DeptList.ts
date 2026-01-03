import {ref} from "vue";
import {useThrottleFn} from "@vueuse/core"
import type {DingDeptDto} from "@/application/model/dto/DingDeptDto.ts";
import dingDeptApi from "@/application/api/dingDeptApi.ts";

const items = ref<DingDeptDto[]>([])
const loading = ref(false)

export default function useDeptList() {
  const load = async (force: boolean = false) => {
    if (!force && (loading.value || items.value.length > 0)) {
      return
    }
    try {
      loading.value = true
      const result = await dingDeptApi.searchDept({})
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
