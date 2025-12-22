import type SalesOrderItemVo from "../vo/SalesOrderItemVo";

export default interface MaterialPlanItemDto {
  id?: number;
  planId?: number;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  demandQty?: number;
  acquiredQty?: number;
  pendingQty?: number;
  materialColor?: string;
  materialSize?: string;
  materialConsumption?: number;
  materialLossRate?: number;
}
