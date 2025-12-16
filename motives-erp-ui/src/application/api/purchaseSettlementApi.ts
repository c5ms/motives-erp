import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type PurchaseSettlementQuery from "@/application/model/query/PurchaseSettlementQuery";
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";

const purchaseSettlementApi = {
  query(params: PurchaseSettlementQuery, page: PageQuery) {
    return http.get<PageResult<PurchaseSettlementDto>>("purchaseSettlement.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<PurchaseSettlementDto>(`purchaseSettlement.getById?id=${id}`);
  },

  save(purchaseSettlement: PurchaseSettlementDto) {
    return http.post<PurchaseSettlementDto>("purchaseSettlement.save", purchaseSettlement);
  }
};

export default purchaseSettlementApi;

