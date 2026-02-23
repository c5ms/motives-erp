import type { BulkOrderItemVo } from "../vo/BulkOrderItemVo"

export interface MaterialPlanItemDto {
  id?: number;
  planId?: number;
  demandQty?: number;
  acquiredQty?: number;
  pendingQty?: number;
  materialConsumption?: number;
  materialLossRate?: number;
  bulkOrderId?: number;
  bulkMaterialId?: number;
  bulkOrderItemId?: number;
  bulkOrderItem?: BulkOrderItemVo;
  customerId?: number;
}
