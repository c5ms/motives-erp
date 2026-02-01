import type ProductionRequestVo from "@/application/model/vo/ProductionRequestVo.ts";
import type ProductionScheduleVo from "@/application/model/vo/ProductionScheduleVo.ts";
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";

export default interface ProductionReportDto {
  id?: number;
  reportDate?: string;
  planId?: number;
  plan?: ProductionRequestVo;
  scheduleId?: number;
  schedule?: ProductionScheduleVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  contractId?: number;
  customerId?: number;
  customer?: CustomerVo;
  factoryId?: number;
  factory?: FactoryVo;
  styleNo?: string;
  color?: string;
  remark?: string;
  materialReleaseDate?: string;
  productionStartDate?: string;
  productionTeam?: string;
  registeredCount?: number;
  attendanceCount?: number;
  cuttingQuantity?: number;
  onlineQuantity?: number;
  offlineQuantity?: number;
  ironingQuantity?: number;
  packagingQuantity?: number;
}
