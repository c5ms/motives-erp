import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialPurchaseQuery} from "@/application/model/query/MaterialPurchaseQuery.ts";
import type MaterialPurchaseDto from "@/application/model/dto/MaterialPurchaseDto.ts";

const materialPurchaseApi = {
  query(params: MaterialPurchaseQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPurchaseDto>>('materialPurchase.query', {...params, ...page})
  },
  listByPlanId(planId: number) {
    return http.get<MaterialPurchaseDto[]>(`materialPurchase.listByPlanId?planId=${planId}`);
  },
  saveSchedule(planId: number, schedule: MaterialPurchaseDto){
    return http.post<MaterialPurchaseDto>(`materialPurchase.saveSchedule?planId=${planId}`, schedule);
  },
  deleteSchedule(id: number) {
    return http.post(`materialPurchase.deleteSchedule?id=${id}`);
  },
};

export default materialPurchaseApi;
