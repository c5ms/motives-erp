import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type PurchaseSettlementQuery from "@/application/model/query/PurchaseSettlementQuery";
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";
import type PurchaseSettlementItemDto from "@/application/model/dto/PurchaseSettlementItemDto";
import type SettlementOrderDto from "@/application/model/dto/SettlementOrderDto";
import type SettlementOrderItemsCommand from "@/application/model/command/SettlementOrderItemsCommand";
import type SettlementOrderFeeDetailDto from "@/application/model/dto/SettlementOrderFeeDetailDto";
import type SettlementOrderFeeDetailsCommand from "@/application/model/command/SettlementOrderFeeDetailsCommand";
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo";
import type PurchaseSettlementOtherFeeDto from "@/application/model/dto/PurchaseSettlementOtherFeeDto";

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
    return http.post<SettlementOrderDto>("purchaseSettlement.createOrder", command);
  },

  submitOrder(orderId: number) {
    return http.post<SettlementOrderDto>(`purchaseSettlement.submitOrder?orderId=${orderId}`);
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

  saveOrderItems(command: SettlementOrderItemsCommand) {
    return http.post<void>("purchaseSettlement.saveOrderItems", command);
  },

  updateOtherFeeSettled(command: {settlementId: number; orderId: number; hasOtherFee: boolean}) {
    return http.post<void>("purchaseSettlement.updateOtherFeeSettled", command);
  },

  feeDetails(settlementOrderId: number) {
    return http.get<SettlementOrderFeeDetailDto[]>("purchaseSettlement.feeDetails", {settlementOrderId});
  },

  saveOrderFeeDetails(command: SettlementOrderFeeDetailsCommand) {
    return http.post<void>("purchaseSettlement.saveOrderFeeDetails", command);
  },

  deleteOrderFeeDetails(settlementId: number, settlementOrderId: number, detailIds: number[]) {
    return http.post<void>(`purchaseSettlement.deleteOrderFeeDetails?settlementId=${settlementId}&settlementOrderId=${settlementOrderId}`, detailIds);
  },

  salesOrders(settlementId: number) {
    return http.get<SalesOrderVo[]>("purchaseSettlement.salesOrders", {settlementId});
  },

  otherFees(settlementId: number) {
    return http.get<PurchaseSettlementOtherFeeDto[]>("purchaseSettlement.otherFees", {settlementId});
  }
};

export default purchaseSettlementApi;

