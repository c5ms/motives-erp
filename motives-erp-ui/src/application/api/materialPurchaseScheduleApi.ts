import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialPurchaseScheduleQuery} from "@/application/model/query/MaterialPurchaseScheduleQuery.ts";
import type { MaterialPurchaseScheduleDto } from "@/application/model/dto/MaterialPurchaseScheduleDto"

const materialPurchaseScheduleApi = {
  query(params: MaterialPurchaseScheduleQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPurchaseScheduleDto>>('materialPurchaseSchedule.query', {...params, ...page})
  },
  listByPlanId(planId: number) {
    return http.get<MaterialPurchaseScheduleDto[]>(`materialPurchaseSchedule.listByPlanId?planId=${planId}`);
  },
  saveSchedule(planId: number, purchaseSchedule: MaterialPurchaseScheduleDto){
    return http.post<MaterialPurchaseScheduleDto>(`materialPurchaseSchedule.saveSchedule?planId=${planId}`, purchaseSchedule);
  },
  deleteSchedule(id: number) {
    return http.post(`materialPurchaseSchedule.deleteSchedule?id=${id}`);
  },
};

export default materialPurchaseScheduleApi;
