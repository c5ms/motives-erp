import type BulkOrderVo from "../vo/BulkOrderVo.ts";

export default interface DeliverySettlementItemDto {
  id?: number;
  settlementId?: number;
  bulkOrderId?: number;
  deliveryItemId?: number;
  quantity?: number | null;
  price?: number | null;
  settledQuantity?: number | null;
  settledAmount?: number | null;
  bulkOrder?: BulkOrderVo | null;
  adjustedPrice?: number | null;
  adjustedQuantity?: number | null;
  settlementOrderItemId?: number | null;
  adjustedRemark?: string | null;
  feeType?: string | null;
  expectedAmount?: number | null;
  feeRemark?: string | null;
}
