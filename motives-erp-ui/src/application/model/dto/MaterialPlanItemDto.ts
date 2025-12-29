import type BulkOrderItemVo from "../vo/BulkOrderItemVo.ts";

export default interface MaterialPlanItemDto {
  id?: number;
  planId?: number;
  bulkOrderItemId?: number;
  bulkOrderItem?: BulkOrderItemVo;
  demandQty?: number;
  acquiredQty?: number;
  pendingQty?: number;
  materialColor?: string;
  materialSize?: string;
  materialConsumption?: number;
  materialLossRate?: number;
}
