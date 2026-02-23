import type ProductionRequirementType from "@/application/model/enums/ProductionRequirementType.ts";
import type { BulkOrderItemVo } from "../vo/BulkOrderItemVo"

export interface ProductionRequirementDto {
  id?: number;
  planId?: number;
  type?: keyof typeof ProductionRequirementType;
  quantity?: number;
  orderItemId?: number;
  bulkOrderItem?: BulkOrderItemVo;
  schedulePending?: number;
  scheduleActual?: number;
  productionPending?: number;
  productionActual?: number;
}
