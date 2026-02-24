import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { PurchaseSettlementQuery } from "@/application/model/query/PurchaseSettlementQuery";
import type { PurchaseSettlementDto } from "@/application/model/dto/PurchaseSettlementDto";
import type { PurchaseSettlementItemDto } from "@/application/model/dto/PurchaseSettlementItemDto";
import type { SettlementRequestOrderDto } from "@/application/model/dto/SettlementRequestOrderDto";
import type { SettlementRequestOrderItemsCommand } from "@/application/model/command/SettlementRequestOrderItemsCommand";
import type { SettlementRequestOrderFeeDetailDto } from "@/application/model/dto/SettlementRequestOrderFeeDetailDto";
import type { SettlementRequestOrderFeeDetailsCommand } from "@/application/model/command/SettlementRequestOrderFeeDetailsCommand";
import type { PurchaseSettlementOtherFeeDto } from "@/application/model/dto/PurchaseSettlementOtherFeeDto";
import type {BulkOrderDto} from "@/application/model/dto/BulkOrderDto.ts";

const purchaseSettlementApi = {
  query(params: PurchaseSettlementQuery, page: PageQuery) {
    return http.get<PageResult<PurchaseSettlementDto>>("purchaseSettlement.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<PurchaseSettlementDto>("purchaseSettlement.getById", {id});
  },

  items(settlementId: number, settlementOrderId?: number) {
    const params: {settlementId: number; settlementOrderId?: number} = {settlementId};
    if (settlementOrderId != null) {
      params.settlementOrderId = settlementOrderId;
    }
    return http.get<PurchaseSettlementItemDto[]>("purchaseSettlement.items", params);
  },

  createOrder(command: {settlementId: number; amount?: number | null; currency?: string; paymentMethod?: string; remark?: string | null}) {
    return http.post<SettlementRequestOrderDto>("purchaseSettlement.createOrder", command);
  },

  submitOrder(orderId: number) {
    return http.post<SettlementRequestOrderDto>(`purchaseSettlement.submitOrder?orderId=${orderId}`);
  },

  deleteOrder(orderId: number, settlementId: number) {
    return http.post<void>(`purchaseSettlement.deleteOrder?orderId=${orderId}&settlementId=${settlementId}`);
  },

  complete(settlementId: number) {
    return http.post<PurchaseSettlementDto>(`purchaseSettlement.complete?settlementId=${settlementId}`);
  },

  rollback(settlementId: number) {
    return http.post<PurchaseSettlementDto>(`purchaseSettlement.rollback?settlementId=${settlementId}`);
  },

  saveOrderItems(command: SettlementRequestOrderItemsCommand) {
    return http.post<void>("purchaseSettlement.saveOrderItems", command);
  },

  updateOtherFeeSettled(command: {settlementId: number; orderId: number; hasOtherFee: boolean}) {
    return http.post<void>("purchaseSettlement.updateOtherFeeSettled", command);
  },

  feeDetails(settlementOrderId: number) {
    return http.get<SettlementRequestOrderFeeDetailDto[]>("purchaseSettlement.feeDetails", {settlementOrderId});
  },

  saveOrderFeeDetails(command: SettlementRequestOrderFeeDetailsCommand) {
    return http.post<void>("purchaseSettlement.saveOrderFeeDetails", command);
  },

  deleteOrderFeeDetails(settlementId: number, settlementOrderId: number, detailIds: number[]) {
    return http.post<void>(`purchaseSettlement.deleteOrderFeeDetails?settlementId=${settlementId}&settlementOrderId=${settlementOrderId}`, detailIds);
  },

  bulkOrders(settlementId: number) {
    return http.get<BulkOrderDto[]>("purchaseSettlement.bulkOrders", {settlementId});
  },

  otherFees(settlementId: number) {
    return http.get<PurchaseSettlementOtherFeeDto[]>("purchaseSettlement.otherFees", {settlementId});
  }
};

export default purchaseSettlementApi;

