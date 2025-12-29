import type ProductionPlanItemVo from "@/application/model/vo/ProductionPlanItemVo.ts";
import type BulkOrderItemVo from "@/application/model/vo/BulkOrderItemVo.ts";

export default interface ProductionScheduleItemDto {
  id?: number;
  scheduleId?: number;
  planItemId?: number;
  planItem?: ProductionPlanItemVo;
  bulkOrderItemId?: number;
  bulkOrderItem?: BulkOrderItemVo;
  quantity?: number;
}
