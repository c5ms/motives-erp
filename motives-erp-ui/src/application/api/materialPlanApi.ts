import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type MaterialPlanQuery from "@/application/model/query/MaterialPlanQuery.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";

const materialPlanApi = {
  query(params: MaterialPlanQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPlanDto>>("materialPlan.query", {...params, ...page});
  },
  getById(id: number) {
    return http.get<MaterialPlanDto>(`materialPlan.getById?id=${id}`);
  },
  completePurchase(planId: number) {
    return http.post<MaterialPlanDto>(`materialPlan.completePurchase?planId=${planId}`);
  },
  pendingPurchase(planId: number) {
    return http.post<MaterialPlanDto>(`materialPlan.pendingPurchase?planId=${planId}`);
  }
};

export default materialPlanApi;
