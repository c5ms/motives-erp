import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { MaterialRequestQuery } from "@/application/model/query/MaterialRequestQuery"
import type { MaterialRequestDto } from "@/application/model/dto/MaterialRequestDto"
import type {FactoryDto} from "@/application/model/dto/FactoryDto.ts";

const materialRequestApi = {
  query(params: MaterialRequestQuery, page: PageQuery) {
    return http.get<PageResult<MaterialRequestDto>>("materialRequest.query", {...params, ...page});
  },
  getById(id: number) {
    return http.get<MaterialRequestDto>(`materialRequest.getById?id=${id}`);
  },
  completePurchase(planId: number) {
    return http.post<MaterialRequestDto>(`materialRequest.completePurchase?planId=${planId}`);
  },
  pendingPurchase(planId: number) {
    return http.post<MaterialRequestDto>(`materialRequest.pendingPurchase?planId=${planId}`);
  },
  getAvailableReceiveFactories(planId: number) {
    return http.get<FactoryDto[]>(`materialRequest.getAvailableReceiveFactories?planId=${planId}`);
  }
};

export default materialRequestApi;
