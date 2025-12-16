import type ProductionRequirementType from "@/application/model/enums/ProductionRequirementType.ts";
import type SalesOrderItemVo from "../vo/SalesOrderItemVo";

export default interface ProductionRequirementDto {
  id?: number;
  planId?: number;
  type?: keyof typeof ProductionRequirementType;
  quantity?: number;
  orderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  schedulePending?: number;
  scheduleActual?: number;
  productionPending?: number;
  productionActual?: number;
}
