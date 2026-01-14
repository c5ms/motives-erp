import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type ProductionSettlementQuery from "@/application/model/query/ProductionSettlementQuery";
import type ProductionSettlementDto from "@/application/model/dto/ProductionSettlementDto";
import type ProductionSettlementItemDto from "@/application/model/dto/ProductionSettlementItemDto";
import type SettlementOrderDto from "@/application/model/dto/SettlementOrderDto";
import type SettlementOrderItemsCommand from "@/application/model/command/SettlementOrderItemsCommand";
import type SettlementOrderFeeDetailDto from "@/application/model/dto/SettlementOrderFeeDetailDto";
import type SettlementOrderFeeDetailsCommand from "@/application/model/command/SettlementOrderFeeDetailsCommand";
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import type ProductionSettlementOtherFeeDto from "@/application/model/dto/ProductionSettlementOtherFeeDto";

const productionSettlementApi = {
  query(params: ProductionSettlementQuery, page: PageQuery) {
    return http.get<PageResult<ProductionSettlementDto>>("productionSettlement.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<ProductionSettlementDto>("productionSettlement.getById", {id});
  },

  items(settlementId: number, settlementOrderId?: number) {
    const params: {settlementId: number; settlementOrderId?: number} = {settlementId};
    if (settlementOrderId != null) {
      params.settlementOrderId = settlementOrderId;
    }
    return http.get<ProductionSettlementItemDto[]>("productionSettlement.items", params);
  },

  createOrder(command: {settlementId: number; amount?: number | null; currency?: string; paymentMethod?: string; remark?: string | null}) {
    return http.post<SettlementOrderDto>("productionSettlement.createOrder", command);
  },

  submitOrder(orderId: number) {
    return http.post<SettlementOrderDto>(`productionSettlement.submitOrder?orderId=${orderId}`);
  },

  deleteOrder(orderId: number, settlementId: number) {
    return http.post<void>(`productionSettlement.deleteOrder?orderId=${orderId}&settlementId=${settlementId}`);
  },

  complete(settlementId: number) {
    return http.post<ProductionSettlementDto>(`productionSettlement.complete?settlementId=${settlementId}`);
  },

  rollback(settlementId: number) {
    return http.post<ProductionSettlementDto>(`productionSettlement.rollback?settlementId=${settlementId}`);
  },

  saveOrderItems(command: SettlementOrderItemsCommand) {
    return http.post<void>("productionSettlement.saveOrderItems", command);
  },

  updateOtherFeeSettled(command: {settlementId: number; orderId: number; hasOtherFee: boolean}) {
    return http.post<void>("productionSettlement.updateOtherFeeSettled", command);
  },

  feeDetails(settlementOrderId: number) {
    return http.get<SettlementOrderFeeDetailDto[]>("productionSettlement.feeDetails", {settlementOrderId});
  },

  saveOrderFeeDetails(command: SettlementOrderFeeDetailsCommand) {
    return http.post<void>("productionSettlement.saveOrderFeeDetails", command);
  },

  deleteOrderFeeDetails(settlementId: number, settlementOrderId: number, detailIds: number[]) {
    return http.post<void>(`productionSettlement.deleteOrderFeeDetails?settlementId=${settlementId}&settlementOrderId=${settlementOrderId}`, detailIds);
  },

  bulkOrders(settlementId: number) {
    return http.get<BulkOrderVo[]>("productionSettlement.bulkOrders", {settlementId});
  },

  otherFees(settlementId: number) {
    return http.get<ProductionSettlementOtherFeeDto[]>("productionSettlement.otherFees", {settlementId});
  }
};

export default productionSettlementApi;

