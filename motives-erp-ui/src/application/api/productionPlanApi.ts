import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type ProductionPlanQuery from "@/application/model/query/ProductionPlanQuery";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto";

const productionPlanApi = {
  query(params: ProductionPlanQuery, page: PageQuery) {
    return http.get<PageResult<ProductionPlanDto>>("productionPlan.query", {...params, ...page});
  },
  completeSchedule(planId: number) {
    return http.post(`productionPlan.completeSchedule?planId=${planId}`);
  },
  completeProduction(planId: number) {
    return http.post(`productionPlan.completeProduction?planId=${planId}`);
  }
};

export default productionPlanApi;
