import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";
import type ProductionPlanItemDto from "@/application/model/dto/ProductionPlanItemDto.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";

export default interface ProductionPlanDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  salesOrderId?: number;
  salesOrder?: SalesOrderVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  scheduleCompleted?: boolean;
  productionCompleted?: boolean;
  demand?: number;
  scheduled?: number;
  produced?: number;
  totalAmount?: number;
  items?: ProductionPlanItemDto[];
  schedules?: ProductionScheduleDto[];
}
