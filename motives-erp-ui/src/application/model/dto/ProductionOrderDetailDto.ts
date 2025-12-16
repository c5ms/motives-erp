import type SalesOrderItemVo from "../vo/SalesOrderItemVo";

export interface ProductionOrderDetailDto {
  id?: number;
  version?: number;
  productionRequirementId?: number;
  salesOrderId?: number;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  quantity?: number;
  productionOrderItemId?: number;
}
