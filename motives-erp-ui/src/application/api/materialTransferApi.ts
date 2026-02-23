import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { MaterialTransferDto } from "@/application/model/dto/MaterialTransferDto";
import type { MaterialTransferQuery } from "@/application/model/query/MaterialTransferQuery";

const materialTransferApi = {
  query(params: MaterialTransferQuery, page: PageQuery) {
    return http.get<PageResult<MaterialTransferDto>>("materialTransfer.query", {...params, ...page});
  },

  listByPlanId(planId: number) {
    return http.get<MaterialTransferDto[]>(`materialTransfer.listByPlanId?planId=${planId}`);
  },

  saveTransfer(planId: number, transfer: MaterialTransferDto) {
    return http.post<MaterialTransferDto>(`materialTransfer.saveTransfer?planId=${planId}`, transfer);
  },

  deleteTransfer(id: number) {
    return http.post(`materialTransfer.deleteTransfer?id=${id}`);
  },

  queryAvailableForTransferOrder(params: MaterialTransferQuery, page: PageQuery) {
    return http.get<PageResult<MaterialTransferDto>>("materialTransfer.queryAvailableForTransferOrder", {...params, ...page});
  },
};

export default materialTransferApi;
