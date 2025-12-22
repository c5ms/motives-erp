import type MaterialPlanItemVo from "../vo/MaterialPlanItemVo";
import type SalesOrderItemVo from "../vo/SalesOrderItemVo";

export default interface MaterialScheduleItemDto {
  id?: number;
  scheduleId?: number;
  planItemId?: number;
  planItem?: MaterialPlanItemVo;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  supplierMaterialId?: number;
  quantity?: number;
}
