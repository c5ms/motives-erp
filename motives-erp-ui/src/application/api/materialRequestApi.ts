import client from "@/framework/util/apiClient.ts";
import type { MaterialRequestQuery } from "@/application/model/query/MaterialRequestQuery"
import type { MaterialRequestDto } from "@/application/model/dto/MaterialRequestDto"
import type {FactoryDto} from "@/application/model/dto/FactoryDto.ts";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const materialRequestApi = {
  query(params: MaterialRequestQuery, page: PageQuery) {
    return client.get<PageResult<MaterialRequestDto>>("materialRequest.query", {...params, ...page});
  },
  getById(id: number) {
    return client.get<MaterialRequestDto>(`materialRequest.getById?id=${id}`);
  },
  completePurchase(planId: number) {
    return client.post<MaterialRequestDto>(`materialRequest.completePurchase?planId=${planId}`);
  },
  pendingPurchase(planId: number) {
    return client.post<MaterialRequestDto>(`materialRequest.pendingPurchase?planId=${planId}`);
  },
  getAvailableReceiveFactories(planId: number) {
    return client.get<FactoryDto[]>(`materialRequest.getAvailableReceiveFactories?planId=${planId}`);
  }
};

export default materialRequestApi;
