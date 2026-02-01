import type BulkOrderVo from "./BulkOrderVo.ts";
import type CustomerVo from "./CustomerVo";
import type ProductionPlanStatus from "../enums/ProductionRequestStatus.ts";
import type ProductionPlanType from "../enums/ProductionRequestType.ts";

export default interface ProductionRequestVo {
  id?: number;
  orderId?: number;
  bulkOrder?: BulkOrderVo;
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


