import type SalesOrderVo from "./SalesOrderVo";
import type CustomerVo from "./CustomerVo";
import type ProductionPlanStatus from "../enums/ProductionPlanStatus";
import type ProductionPlanType from "../enums/ProductionPlanType";

export default interface ProductionPlanVo {
  id?: number;
  orderId?: number;
  salesOrder?: SalesOrderVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  type?: keyof typeof ProductionPlanType;
  productionStatus?: keyof typeof ProductionPlanStatus;
  schedulePending?: number;
  scheduleActual?: number;
  productionPending?: number;
  productionActual?: number;
}


