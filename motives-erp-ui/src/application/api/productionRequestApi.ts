import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { ProductionRequestQuery } from "@/application/model/query/ProductionRequestQuery"
import type { ProductionRequestDto } from "@/application/model/dto/ProductionRequestDto"
import type { ProductionScheduleDto } from "@/application/model/dto/ProductionScheduleDto";

const productionRequestApi = {
  getById(id: number) {
    return http.get<ProductionRequestDto>(`productionRequest.getById?id=${id}`);
  },
  query(params: ProductionRequestQuery, page: PageQuery) {
    return http.get<PageResult<ProductionRequestDto>>("productionRequest.query", {...params, ...page});
  },
  completeSchedule(planId: number) {
    return http.post<ProductionRequestDto>(`productionRequest.completeSchedule?planId=${planId}`);
  },
  pendingSchedule(planId: number) {
    return http.post<ProductionRequestDto>(`productionRequest.pendingSchedule?planId=${planId}`);
  },
  completeProduction(planId: number) {
    return http.post<ProductionRequestDto>(`productionRequest.completeProduction?planId=${planId}`);
  },
  pendingProduction(planId: number) {
    return http.post<ProductionRequestDto>(`productionRequest.pendingProduction?planId=${planId}`);
  }
};

export default productionRequestApi;
