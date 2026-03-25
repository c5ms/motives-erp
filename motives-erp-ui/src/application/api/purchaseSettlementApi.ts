import client from "@/framework/util/apiClient.ts";
import type { PurchaseSettlementQuery } from "@/application/model/query/PurchaseSettlementQuery";
import type { PurchaseSettlementDto } from "@/application/model/dto/PurchaseSettlementDto";
import type { PurchaseSettlementItemDto } from "@/application/model/dto/PurchaseSettlementItemDto";
import type { SettlementRequestOrderDto } from "@/application/model/dto/SettlementRequestOrderDto";
import type { SettlementRequestOrderUpdateItemsCommand } from "@/application/model/command/SettlementRequestOrderUpdateItemsCommand";
import type { SettlementRequestOrderFeeDetailDto } from "@/application/model/dto/SettlementRequestOrderFeeDetailDto";
import type { SettlementRequestOrderUpdateFeeDetailsCommand } from "@/application/model/command/SettlementRequestOrderUpdateFeeDetailsCommand";
import type { PurchaseSettlementOtherFeeDto } from "@/application/model/dto/PurchaseSettlementOtherFeeDto";
import type {BulkOrderDto} from "@/application/model/dto/BulkOrderDto.ts";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";
import type {MaterialPurchaseReceiverDto} from "@/application/model/dto/MaterialPurchaseReceiverDto.ts";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import type {MaterialPurchaseFeeDto} from "@/application/model/dto/MaterialPurchaseFeeDto.ts";

const purchaseSettlementApi = {
  query(params: PurchaseSettlementQuery, page: PageQuery) {
    return client.get<PageResult<PurchaseSettlementDto>>("purchaseSettlement.query", {...params, ...page});
  },

  getById(id: number) {
    return client.get<PurchaseSettlementDto>("purchaseSettlement.getById", {id});
  },

  items(settlementId: number, settlementOrderId?: number) {
    const params: {settlementId: number; settlementOrderId?: number} = {settlementId};
    if (settlementOrderId != null) {
      params.settlementOrderId = settlementOrderId;
    }
    return client.get<PurchaseSettlementItemDto[]>("purchaseSettlement.items", params);
  },

  itemsByIds(settlementItemIds: number[]) {
    return client.post<PurchaseSettlementItemDto[]>("purchaseSettlement.itemsByIds", settlementItemIds);
  },

  createOrder(command: {settlementId: number; amount?: number | null; currency?: string; paymentMethod?: string; remark?: string | null}) {
    return client.post<SettlementRequestOrderDto>("purchaseSettlement.createOrder", command);
  },

  submitOrder(orderId: number) {
    return client.post<SettlementRequestOrderDto>(`purchaseSettlement.submitOrder?orderId=${orderId}`);
  },

  deleteOrder(orderId: number, settlementId: number) {
    return client.post<void>(`purchaseSettlement.deleteOrder?orderId=${orderId}&settlementId=${settlementId}`);
  },

  complete(settlementId: number) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.complete?settlementId=${settlementId}`);
  },

  rollback(settlementId: number) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.rollback?settlementId=${settlementId}`);
  },

  saveOrderItems(command: SettlementRequestOrderUpdateItemsCommand) {
    return client.post<void>("purchaseSettlement.saveOrderItems", command);
  },

  updateOtherFeeSettled(command: {settlementId: number; orderId: number; hasOtherFee: boolean}) {
    return client.post<void>("purchaseSettlement.updateOtherFeeSettled", command);
  },

  feeDetails(settlementOrderId: number) {
    return client.get<SettlementRequestOrderFeeDetailDto[]>("purchaseSettlement.feeDetails", {settlementOrderId});
  },

  saveOrderFeeDetails(command: SettlementRequestOrderUpdateFeeDetailsCommand) {
    return client.post<void>("purchaseSettlement.saveOrderFeeDetails", command);
  },

  deleteOrderFeeDetails(settlementId: number, settlementOrderId: number, detailIds: number[]) {
    return client.post<void>(`purchaseSettlement.deleteOrderFeeDetails?settlementId=${settlementId}&settlementOrderId=${settlementOrderId}`, detailIds);
  },

  bulkOrders(settlementId: number) {
    return client.get<BulkOrderDto[]>("purchaseSettlement.bulkOrders", {settlementId});
  },

  otherFees(settlementId: number) {
    return client.get<PurchaseSettlementOtherFeeDto[]>("purchaseSettlement.otherFees", {settlementId});
  },
};

export default purchaseSettlementApi;

