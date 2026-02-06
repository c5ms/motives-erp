import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type ShippingSettlementQuery from "@/application/model/query/ShippingSettlementQuery";
import type ShippingSettlementDto from "@/application/model/dto/ShippingSettlementDto";
import type ShippingSettlementItemDto from "@/application/model/dto/ShippingSettlementItemDto";
import type SettlementOrderDto from "@/application/model/dto/SettlementOrderDto";
import type SettlementOrderItemsCommand from "@/application/model/command/SettlementOrderItemsCommand";
import type SettlementOrderFeeDetailDto from "@/application/model/dto/SettlementOrderFeeDetailDto";
import type SettlementOrderFeeDetailsCommand from "@/application/model/command/SettlementOrderFeeDetailsCommand";
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import type ProductionSettlementOtherFeeDto from "@/application/model/dto/ProductionSettlementOtherFeeDto";

const shippingSettlementApi = {
  query(params: ShippingSettlementQuery, page: PageQuery) {
    return http.get<PageResult<ShippingSettlementDto>>("shippingSettlement.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<ShippingSettlementDto>("shippingSettlement.getById", {id});
  },

  items(settlementId: number, settlementOrderId?: number) {
    const params: {settlementId: number; settlementOrderId?: number} = {settlementId};
    if (settlementOrderId != null) {
      params.settlementOrderId = settlementOrderId;
    }
    return http.get<ShippingSettlementItemDto[]>("shippingSettlement.items", params);
  },

  createOrder(command: {settlementId: number; amount?: number | null; currency?: string; paymentMethod?: string; remark?: string | null}) {
    return http.post<SettlementOrderDto>("shippingSettlement.createOrder", command);
  },

  submitOrder(orderId: number) {
    return http.post<SettlementOrderDto>(`shippingSettlement.submitOrder?orderId=${orderId}`);
  },

  deleteOrder(orderId: number, settlementId: number) {
    return http.post<void>(`shippingSettlement.deleteOrder?orderId=${orderId}&settlementId=${settlementId}`);
  },

  complete(settlementId: number) {
    return http.post<ShippingSettlementDto>(`shippingSettlement.complete?settlementId=${settlementId}`);
  },

  rollback(settlementId: number) {
    return http.post<ShippingSettlementDto>(`shippingSettlement.rollback?settlementId=${settlementId}`);
  },

  saveOrderItems(command: SettlementOrderItemsCommand) {
    return http.post<void>("shippingSettlement.saveOrderItems", command);
  },

  updateOtherFeeSettled(command: {settlementId: number; orderId: number; hasOtherFee: boolean}) {
    return http.post<void>("shippingSettlement.updateOtherFeeSettled", command);
  },

  feeDetails(settlementOrderId: number) {
    return http.get<SettlementOrderFeeDetailDto[]>("shippingSettlement.feeDetails", {settlementOrderId});
  },

  saveOrderFeeDetails(command: SettlementOrderFeeDetailsCommand) {
    return http.post<void>("shippingSettlement.saveOrderFeeDetails", command);
  },

  deleteOrderFeeDetails(settlementId: number, settlementOrderId: number, detailIds: number[]) {
    return http.post<void>(`shippingSettlement.deleteOrderFeeDetails?settlementId=${settlementId}&settlementOrderId=${settlementOrderId}`, detailIds);
  },

  bulkOrders(settlementId: number) {
    return http.get<BulkOrderVo[]>("shippingSettlement.bulkOrders", {settlementId});
  },

  otherFees(settlementId: number) {
    return http.get<ProductionSettlementOtherFeeDto[]>("shippingSettlement.otherFees", {settlementId});
  }
};

export default shippingSettlementApi;
