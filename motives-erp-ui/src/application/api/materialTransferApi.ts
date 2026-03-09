import client from "@/framework/util/apiClient.ts";
import type { MaterialTransferDto } from "@/application/model/dto/MaterialTransferDto";
import type { MaterialTransferQuery } from "@/application/model/query/MaterialTransferQuery";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const materialTransferApi = {
  query(params: MaterialTransferQuery, page: PageQuery) {
    return client.get<PageResult<MaterialTransferDto>>("materialTransfer.query", {...params, ...page});
  },

  listByPlanId(planId: number) {
    return client.get<MaterialTransferDto[]>(`materialTransfer.listByPlanId?planId=${planId}`);
  },

  saveTransfer(planId: number, transfer: MaterialTransferDto) {
    return client.post<MaterialTransferDto>(`materialTransfer.saveTransfer?planId=${planId}`, transfer);
  },

  deleteTransfer(id: number) {
    return client.post(`materialTransfer.deleteTransfer?id=${id}`);
  },

  queryAvailableForTransferOrder(params: MaterialTransferQuery, page: PageQuery) {
    return client.get<PageResult<MaterialTransferDto>>("materialTransfer.queryAvailableForTransferOrder", {...params, ...page});
  },
};

export default materialTransferApi;
