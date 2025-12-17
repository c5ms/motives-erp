import type {ProductionOrderDetailDto} from "./ProductionOrderDetailDto";
import type ProductionPlanVo from "../vo/ProductionPlanVo";
import type SalesOrderVo from "../vo/SalesOrderVo";

export interface ProductionOrderItemDto {
  id?: number;
  version?: number;
  productionPlanId?: number;
  salesOrderId?: number;
  productionOrderId?: number;
  productionPlan?: ProductionPlanVo;
  salesOrder?: SalesOrderVo;
  details?: ProductionOrderDetailDto[];
}
