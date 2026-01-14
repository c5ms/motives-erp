import type BulkOrderItemVo from "@/application/model/vo/BulkOrderItemVo.ts";

export default interface ProductionPlanItemDto {
  id?: number;
  planId?: number;
  type?: string;
  bulkOrderItemId?: number;
  bulkOrderItem?: BulkOrderItemVo;
  demand?: number;
  scheduled?: number;
  produced?: number;
}
