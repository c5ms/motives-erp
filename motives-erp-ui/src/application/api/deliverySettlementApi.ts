import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type DeliverySettlementQuery from "@/application/model/query/DeliverySettlementQuery";
import type DeliverySettlementDto from "@/application/model/dto/DeliverySettlementDto";
import type DeliverySettlementItemDto from "@/application/model/dto/DeliverySettlementItemDto";
import type SettlementRequestOrderDto from "@/application/model/dto/SettlementRequestOrderDto";
import type SettlementRequestOrderItemsCommand from "@/application/model/command/SettlementRequestOrderItemsCommand";
import type SettlementRequestOrderFeeDetailDto from "@/application/model/dto/SettlementRequestOrderFeeDetailDto";
import type SettlementRequestOrderFeeDetailsCommand from "@/application/model/command/SettlementRequestOrderFeeDetailsCommand";
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import type ProductionSettlementOtherFeeDto from "@/application/model/dto/ProductionSettlementOtherFeeDto";

const deliverySettlementApi = {
  query(params: DeliverySettlementQuery, page: PageQuery) {
    return http.get<PageResult<DeliverySettlementDto>>("deliverySettlement.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<DeliverySettlementDto>("deliverySettlement.getById", {id});
  },

  items(settlementId: number, settlementOrderId?: number) {
    const params: {settlementId: number; settlementOrderId?: number} = {settlementId};
    if (settlementOrderId != null) {
      params.settlementOrderId = settlementOrderId;
    }
    return http.get<DeliverySettlementItemDto[]>("deliverySettlement.items", params);
  },

  createOrder(command: {settlementId: number; amount?: number | null; currency?: string; paymentMethod?: string; remark?: string | null}) {
    return http.post<SettlementRequestOrderDto>("deliverySettlement.createOrder", command);
  },

  submitOrder(orderId: number) {
    return http.post<SettlementRequestOrderDto>(`deliverySettlement.submitOrder?orderId=${orderId}`);
  },

  deleteOrder(orderId: number, settlementId: number) {
    return http.post<void>(`deliverySettlement.deleteOrder?orderId=${orderId}&settlementId=${settlementId}`);
  },

  complete(settlementId: number) {
    return http.post<DeliverySettlementDto>(`deliverySettlement.complete?settlementId=${settlementId}`);
  },

  rollback(settlementId: number) {
    return http.post<DeliverySettlementDto>(`deliverySettlement.rollback?settlementId=${settlementId}`);
  },

  saveOrderItems(command: SettlementRequestOrderItemsCommand) {
    return http.post<void>("deliverySettlement.saveOrderItems", command);
  },

  updateOtherFeeSettled(command: {settlementId: number; orderId: number; hasOtherFee: boolean}) {
    return http.post<void>("deliverySettlement.updateOtherFeeSettled", command);
  },

  feeDetails(settlementOrderId: number) {
    return http.get<SettlementRequestOrderFeeDetailDto[]>("deliverySettlement.feeDetails", {settlementOrderId});
  },

  saveOrderFeeDetails(command: SettlementRequestOrderFeeDetailsCommand) {
    return http.post<void>("deliverySettlement.saveOrderFeeDetails", command);
  },

  deleteOrderFeeDetails(settlementId: number, settlementOrderId: number, detailIds: number[]) {
    return http.post<void>(`deliverySettlement.deleteOrderFeeDetails?settlementId=${settlementId}&settlementOrderId=${settlementOrderId}`, detailIds);
  },

  bulkOrders(settlementId: number) {
    return http.get<BulkOrderVo[]>("deliverySettlement.bulkOrders", {settlementId});
  },

  otherFees(settlementId: number) {
    return http.get<ProductionSettlementOtherFeeDto[]>("deliverySettlement.otherFees", {settlementId});
  }
};

export default deliverySettlementApi;
