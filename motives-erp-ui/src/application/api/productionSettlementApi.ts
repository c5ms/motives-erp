import client from "@/framework/util/apiClient.ts";
import type { ProductionSettlementQuery } from "@/application/model/query/ProductionSettlementQuery";
import type { ProductionSettlementDto } from "@/application/model/dto/ProductionSettlementDto";
import type { ProductionSettlementItemDto } from "@/application/model/dto/ProductionSettlementItemDto";
import type { SettlementRequestOrderDto } from "@/application/model/dto/SettlementRequestOrderDto";
import type { SettlementRequestOrderItemsCommand } from "@/application/model/command/SettlementRequestOrderItemsCommand";
import type { SettlementRequestOrderFeeDetailDto } from "@/application/model/dto/SettlementRequestOrderFeeDetailDto";
import type { SettlementRequestOrderFeeDetailsCommand } from "@/application/model/command/SettlementRequestOrderFeeDetailsCommand";
import type { ProductionSettlementOtherFeeDto } from "@/application/model/dto/ProductionSettlementOtherFeeDto";
import type {BulkOrderDto} from "@/application/model/dto/BulkOrderDto.ts";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const productionSettlementApi = {
  query(params: ProductionSettlementQuery, page: PageQuery) {
    return client.get<PageResult<ProductionSettlementDto>>("productionSettlement.query", {...params, ...page});
  },

  getById(id: number) {
    return client.get<ProductionSettlementDto>("productionSettlement.getById", {id});
  },

  items(settlementId: number, settlementOrderId?: number) {
    const params: {settlementId: number; settlementOrderId?: number} = {settlementId};
    if (settlementOrderId != null) {
      params.settlementOrderId = settlementOrderId;
    }
    return client.get<ProductionSettlementItemDto[]>("productionSettlement.items", params);
  },

  createOrder(command: {settlementId: number; amount?: number | null; currency?: string; paymentMethod?: string; remark?: string | null}) {
    return client.post<SettlementRequestOrderDto>("productionSettlement.createOrder", command);
  },

  submitOrder(orderId: number) {
    return client.post<SettlementRequestOrderDto>(`productionSettlement.submitOrder?orderId=${orderId}`);
  },

  deleteOrder(orderId: number, settlementId: number) {
    return client.post<void>(`productionSettlement.deleteOrder?orderId=${orderId}&settlementId=${settlementId}`);
  },

  complete(settlementId: number) {
    return client.post<ProductionSettlementDto>(`productionSettlement.complete?settlementId=${settlementId}`);
  },

  rollback(settlementId: number) {
    return client.post<ProductionSettlementDto>(`productionSettlement.rollback?settlementId=${settlementId}`);
  },

  saveOrderItems(command: SettlementRequestOrderItemsCommand) {
    return client.post<void>("productionSettlement.saveOrderItems", command);
  },

  updateOtherFeeSettled(command: {settlementId: number; orderId: number; hasOtherFee: boolean}) {
    return client.post<void>("productionSettlement.updateOtherFeeSettled", command);
  },

  feeDetails(settlementOrderId: number) {
    return client.get<SettlementRequestOrderFeeDetailDto[]>("productionSettlement.feeDetails", {settlementOrderId});
  },

  saveOrderFeeDetails(command: SettlementRequestOrderFeeDetailsCommand) {
    return client.post<void>("productionSettlement.saveOrderFeeDetails", command);
  },

  bulkOrders(settlementId: number) {
    return client.get<BulkOrderDto[]>("productionSettlement.bulkOrders", {settlementId});
  },

  otherFees(settlementId: number) {
    return client.get<ProductionSettlementOtherFeeDto[]>("productionSettlement.otherFees", {settlementId});
  }
};

export default productionSettlementApi;

