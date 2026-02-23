import type ProductionRequirementType from "../enums/ProductionRequirementType";

export interface ProductionRequirementVo {
  id?: number;
  type?: keyof typeof ProductionRequirementType;
  quantity?: number;
  schedulePending?: number;
  scheduleActual?: number;
  productionPending?: number;
  productionActual?: number;
}
