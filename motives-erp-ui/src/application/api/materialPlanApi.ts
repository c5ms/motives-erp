import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type MaterialPlanQuery from "@/application/model/query/MaterialPlanQuery";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto";

const materialPlanApi = {
  query(params: MaterialPlanQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPlanDto>>("materialPlan.query", {...params, ...page});
  },
  getById(id: number) {
    return http.get<MaterialPlanDto>(`materialPlan.getById?id=${id}`);
  }
};

export default materialPlanApi;
