import {ref} from "vue";
import clauseApi from "@/application/api/clauseApi.ts";
import type ClauseDto from "@/application/model/dto/ClauseDto.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import ClauseStatus from "@/application/model/enums/ClauseStatus.ts";
import type {PageResult} from "@/framework/util/useApiClient.ts";
import {useThrottleFn} from "@vueuse/core";

const items = ref<ClauseDto[]>([]);
const loading = ref(false);

export default function useClauseList() {

  const load = async (force: boolean = false) => {
    if (!force && (loading.value || items.value.length > 0)) {
      return;
    }
    try {
      loading.value = true;
      const result = await clauseApi.query(
        {
          type: ClauseType.PRODUCTION_CONTRACT.name,
          status: ClauseStatus.ENABLED.name,
        } as any,
        {
          page: 0,
          size: 100,
        }
      ) as PageResult<ClauseDto>;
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

