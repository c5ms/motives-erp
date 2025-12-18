import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type ProductionPlanQuery from "@/application/model/query/ProductionPlanQuery";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto";

const productionPlanApi = {
  getById(id: number) {
    return http.get<ProductionPlanDto>(`productionPlan.getById?id=${id}`);
  },
  query(params: ProductionPlanQuery, page: PageQuery) {
    return http.get<PageResult<ProductionPlanDto>>("productionPlan.query", {...params, ...page});
  }
};

export default productionPlanApi;
