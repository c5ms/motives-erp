import {ref} from "vue";
import companyProfileApi from "@/application/api/companyProfileApi.ts";
import type CompanyProfileDto from "@/application/model/dto/CompanyProfileDto.ts";
import CompanyProfileStatus from "@/application/model/enums/CompanyProfileStatus.ts";
import {useThrottleFn} from "@vueuse/core";

const items = ref<CompanyProfileDto[]>([]);
const loading = ref(false);

export default function useCompanyProfileList() {

  const load = async (force: boolean = false) => {
    if (!force && (loading.value || items.value.length > 0)) {
      return;
    }
    try {
      loading.value = true;
      const result = await companyProfileApi.query(
        {
          status: CompanyProfileStatus.ENABLED.name,
        } as any,
        {
          page: 0,
          size: 100,
        }
      ) as any;
      items.value = result.items || [];
    } finally {
      loading.value = false;
    }
  };

  return {
    load: useThrottleFn(load),
    items,
    loading,
  };
}

