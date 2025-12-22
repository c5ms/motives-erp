import type ProductionPlanItemVo from "@/application/model/vo/ProductionPlanItemVo.ts";
import type SalesOrderItemVo from "@/application/model/vo/SalesOrderItemVo.ts";

export default interface ProductionReportItemDto {
  id?: number;
  reportId?: number;
  planItemId?: number;
  planItem?: ProductionPlanItemVo;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  quantity?: number;
  defectiveQuantity?: number;
}