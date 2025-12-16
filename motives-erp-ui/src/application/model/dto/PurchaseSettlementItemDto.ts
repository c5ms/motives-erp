export default interface PurchaseSettlementItemDto {
  id?: number;
  settlementId?: number;
  salesOrderId?: number;
  purchaseOrderItemId?: number;
  materialRequirementId?: number | null;
  salesOrderItemId?: number | null;
  quantity?: number | null;
  price?: number | null;
  settledQuantity?: number | null;
}
