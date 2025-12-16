import type {ProductionOrderDetailDto} from "./ProductionOrderDetailDto";
import type ProductionPlanDto from "./ProductionPlanDto";

export interface ProductionOrderItemDto {
  id?: number;
  version?: number;
  productionPlanId?: number;
  salesOrderId?: number;
  productionOrderId?: number;
  productionPlan?: ProductionPlanDto;
  details?: ProductionOrderDetailDto[];
}
