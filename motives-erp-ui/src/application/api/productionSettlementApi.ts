import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { ProductionSettlementQuery } from "@/application/model/query/ProductionSettlementQuery";
import type { ProductionSettlementDto } from "@/application/model/dto/ProductionSettlementDto";
import type { ProductionSettlementItemDto } from "@/application/model/dto/ProductionSettlementItemDto";
import type { SettlementRequestOrderDto } from "@/application/model/dto/SettlementRequestOrderDto";
import type { SettlementRequestOrderItemsCommand } from "@/application/model/command/SettlementRequestOrderItemsCommand";
import type { SettlementRequestOrderFeeDetailDto } from "@/application/model/dto/SettlementRequestOrderFeeDetailDto";
import type { SettlementRequestOrderFeeDetailsCommand } from "@/application/model/command/SettlementRequestOrderFeeDetailsCommand";
import type { BulkOrderVo } from "@/application/model/vo/BulkOrderVo"
import type { ProductionSettlementOtherFeeDto } from "@/application/model/dto/ProductionSettlementOtherFeeDto";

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
    return http.post<SettlementRequestOrderDto>("productionSettlement.createOrder", command);
  },

  submitOrder(orderId: number) {
    return http.post<SettlementRequestOrderDto>(`productionSettlement.submitOrder?orderId=${orderId}`);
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

  saveOrderItems(command: SettlementRequestOrderItemsCommand) {
    return http.post<void>("productionSettlement.saveOrderItems", command);
  },

  updateOtherFeeSettled(command: {settlementId: number; orderId: number; hasOtherFee: boolean}) {
    return http.post<void>("productionSettlement.updateOtherFeeSettled", command);
  },

  feeDetails(settlementOrderId: number) {
    return http.get<SettlementRequestOrderFeeDetailDto[]>("productionSettlement.feeDetails", {settlementOrderId});
  },

  saveOrderFeeDetails(command: SettlementRequestOrderFeeDetailsCommand) {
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

