import ProductionPlanStatus from "@/application/model/enums/ProductionPlanStatus.ts";
import ProductionPlanType from "@/application/model/enums/ProductionPlanType.ts";
import ProductionScheduleStatus from "@/application/model/enums/ProductionScheduleStatus.ts";

export default interface ProductionPlanQuery {
  orderId?: number;
  customerId?: number;
  type?: keyof typeof ProductionPlanType;
  scheduleStatus?: keyof typeof ProductionScheduleStatus;
  productionStatus?: keyof typeof ProductionPlanStatus;
}
