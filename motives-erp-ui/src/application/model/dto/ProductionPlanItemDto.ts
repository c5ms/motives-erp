import type SalesOrderItemVo from "@/application/model/vo/SalesOrderItemVo.ts";

export default interface ProductionPlanItemDto {
  id?: number;
  planId?: number;
  type?: string;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  demand?: number;
  scheduled?: number;
  produced?: number;
}
