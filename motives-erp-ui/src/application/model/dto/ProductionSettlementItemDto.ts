import type BulkOrderVo from "../vo/BulkOrderVo.ts";

export default interface ProductionSettlementItemDto {
  id?: number;
  settlementId?: number;
  bulkOrderId?: number;
  productionItemId?: number;
  quantity?: number | null;
  price?: number | null;
  settledQuantity?: number | null;
  bulkOrder?: BulkOrderVo | null;
  adjustedPrice?: number | null;
  adjustedQuantity?: number | null;
  settlementOrderItemId?: number | null;
  adjustedRemark?: string | null;
}

