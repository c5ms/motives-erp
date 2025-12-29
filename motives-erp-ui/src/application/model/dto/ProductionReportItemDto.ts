import type ProductionPlanItemVo from "@/application/model/vo/ProductionPlanItemVo.ts";
import type BulkOrderItemVo from "@/application/model/vo/BulkOrderItemVo.ts";

export default interface ProductionReportItemDto {
  id?: number;
  reportId?: number;
  planItemId?: number;
  planItem?: ProductionPlanItemVo;
  bulkOrderItemId?: number;
  bulkOrderItem?: BulkOrderItemVo;
  quantity?: number;
  defectiveQuantity?: number;
}
