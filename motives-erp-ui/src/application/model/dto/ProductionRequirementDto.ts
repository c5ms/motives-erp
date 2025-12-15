import type ProductionRequirementType from "@/application/model/enums/ProductionRequirementType.ts";

export default interface ProductionRequirementDto {
  id?: number;
  planId?: number;
  type?: keyof typeof ProductionRequirementType;
  quantity?: number;
  orderItemId?: number;
  salesOrderItem?: any;
  schedulePending?: number;
  scheduleActual?: number;
  productionPending?: number;
  productionActual?: number;
}
