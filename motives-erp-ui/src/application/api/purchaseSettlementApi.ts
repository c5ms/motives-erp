import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type PurchaseSettlementQuery from "@/application/model/query/PurchaseSettlementQuery";
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";
import type PurchaseSettlementItemDto from "@/application/model/dto/PurchaseSettlementItemDto";

const purchaseSettlementApi = {
  query(params: PurchaseSettlementQuery, page: PageQuery) {
    return http.get<PageResult<PurchaseSettlementDto>>("purchaseSettlement.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<PurchaseSettlementDto>("purchaseSettlement.getById", {id});
  },

  items(settlementId: number) {
    return http.get<PurchaseSettlementItemDto[]>("purchaseSettlement.items", {settlementId});
  },

  adjustItems(settlementId: number, items: Array<{id: number; adjustedPrice: number | null; adjustedQuantity: number | null}>) {
    return http.post<void>("purchaseSettlement.adjustItems", items, {params: {settlementId}});
  },

  listItems(settlementId: number) {
    return http.get<PurchaseSettlementItemDto[]>("purchaseSettlement.items", {settlementId});
  }
};

export default purchaseSettlementApi;

