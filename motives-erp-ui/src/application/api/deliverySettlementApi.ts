import client from "@/framework/util/apiClient.ts";
import type { DeliverySettlementQuery } from "@/application/model/query/DeliverySettlementQuery";
import type { DeliverySettlementDto } from "@/application/model/dto/DeliverySettlementDto";
import type { DeliverySettlementItemDto } from "@/application/model/dto/DeliverySettlementItemDto";
import type { SettlementRequestOrderDto } from "@/application/model/dto/SettlementRequestOrderDto";
import type { SettlementRequestOrderItemsCommand } from "@/application/model/command/SettlementRequestOrderItemsCommand";
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto";
import type {BulkOrderDto} from "@/application/model/dto/BulkOrderDto.ts";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const deliverySettlementApi = {
  query(params: DeliverySettlementQuery, page: PageQuery) {
    return client.get<PageResult<DeliverySettlementDto>>("deliverySettlement.query", {...params, ...page});
  },

  getById(id: number) {
    return client.get<DeliverySettlementDto>("deliverySettlement.getById", {id});
  },

  items(settlementId: number, settlementOrderId?: number) {
    const params: {settlementId: number; settlementOrderId?: number} = {settlementId};
    if (settlementOrderId != null) {
      params.settlementOrderId = settlementOrderId;
    }
    return client.get<DeliverySettlementItemDto[]>("deliverySettlement.items", params);
  },

  shipments(settlementId: number) {
    return client.get<BulkShipmentDto[]>("deliverySettlement.shipments", {settlementId});
  },

  createOrder(command: {settlementId: number; amount?: number | null; currency?: string; paymentMethod?: string; remark?: string | null}) {
    return client.post<SettlementRequestOrderDto>("deliverySettlement.createOrder", command);
  },

  submitOrder(orderId: number) {
    return client.post<SettlementRequestOrderDto>(`deliverySettlement.submitOrder?orderId=${orderId}`);
  },

  deleteOrder(orderId: number, settlementId: number) {
    return client.post<void>(`deliverySettlement.deleteOrder?orderId=${orderId}&settlementId=${settlementId}`);
  },

  complete(settlementId: number) {
    return client.post<DeliverySettlementDto>(`deliverySettlement.complete?settlementId=${settlementId}`);
  },

  rollback(settlementId: number) {
    return client.post<DeliverySettlementDto>(`deliverySettlement.rollback?settlementId=${settlementId}`);
  },

  saveOrderItems(command: SettlementRequestOrderItemsCommand) {
    return client.post<void>("deliverySettlement.saveOrderItems", command);
  },

  updateOtherFeeSettled(command: {settlementId: number; orderId: number; hasOtherFee: boolean}) {
    return client.post<void>("deliverySettlement.updateOtherFeeSettled", command);
  },

  bulkOrders(settlementId: number) {
    return client.get<BulkOrderDto[]>("deliverySettlement.bulkOrders", {settlementId});
  }
};

export default deliverySettlementApi;
