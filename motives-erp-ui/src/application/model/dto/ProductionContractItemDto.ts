import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";
import type ProductionScheduleVo from "@/application/model/vo/ProductionScheduleVo.ts";

export default interface ProductionContractItemDto {
  id?: number;
  version?: number;
  scheduleId: number;
  salesOrderId?: number;
  salesOrder?: SalesOrderVo;
  unitPrice?: number;
  currency?: string;
  quantity?: number;
  totalAmount?: number;
  schedule?: ProductionScheduleVo;
}
