import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";
import type ProductionPlanStatus from "@/application/model/enums/ProductionPlanStatus.ts";
import type ProductionPlanType from "@/application/model/enums/ProductionPlanType.ts";
import type ProductionScheduleStatus from "@/application/model/enums/ProductionScheduleStatus.ts";
import type ProductionRequirementDto from "@/application/model/dto/ProductionRequirementDto.ts";

export default interface ProductionPlanDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  orderId?: number;
  salesOrder?: SalesOrderVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  type?: keyof typeof ProductionPlanType;
  scheduleStatus?: keyof typeof ProductionScheduleStatus;
  productionStatus?: keyof typeof ProductionPlanStatus;
  schedulePending?: number;
  scheduleActual?: number;
  productionPending?: number;
  productionActual?: number;
  items?: ProductionRequirementDto[];
}
