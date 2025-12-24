import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type MaterialPlanQueryV2 from "@/application/model/query/MaterialPlanQueryV2";
import type MaterialPlanDtoV2 from "@/application/model/dto/MaterialPlanDtoV2";

const materialPlanApiV2 = {
  query(params: MaterialPlanQueryV2, page: PageQuery) {
    return http.get<PageResult<MaterialPlanDtoV2>>("materialPlanV2.query", {...params, ...page});
  },
  getById(id: number) {
    return http.get<MaterialPlanDtoV2>(`materialPlanV2.getById?id=${id}`);
  },
  completePurchase(planId: number) {
    return http.post<MaterialPlanDtoV2>(`materialPlanV2.completePurchase?planId=${planId}`);
  },
  pendingPurchase(planId: number) {
    return http.post<MaterialPlanDtoV2>(`materialPlanV2.pendingPurchase?planId=${planId}`);
  }
};

export default materialPlanApiV2;
