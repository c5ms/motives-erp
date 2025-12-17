import type SalesOrderItemVo from "../vo/SalesOrderItemVo";
import type ProductionRequirementVo from "../vo/ProductionRequirementVo";

export interface ProductionOrderDetailDto {
  id?: number;
  version?: number;
  productionRequirementId?: number;
  productionRequirement?: ProductionRequirementVo;
  salesOrderId?: number;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  quantity?: number;
  productionOrderItemId?: number;
}
