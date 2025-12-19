import type ProductionPlanItemVo from "@/application/model/vo/ProductionPlanItemVo.ts";
import type SalesOrderItemVo from "@/application/model/vo/SalesOrderItemVo.ts";

export default interface ProductionScheduleItemDto {
  id?: number;
  scheduleId?: number;
  planItemId?: number;
  planItem?: ProductionPlanItemVo;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  quantity?: number;
}
