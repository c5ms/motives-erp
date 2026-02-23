import type { ProductionRequestVo } from "@/application/model/vo/ProductionRequestVo"
import type { ProductionScheduleVo } from "@/application/model/vo/ProductionScheduleVo"
import type { BulkOrderVo } from "@/application/model/vo/BulkOrderVo"
import type { CustomerVo } from "@/application/model/vo/CustomerVo"
import type { FactoryVo } from "@/application/model/vo/FactoryVo"

export interface ProductionReportDto {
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
  additionalQuantity?: number;
  onlineQuantity?: number;
  offlineQuantity?: number;
  ironingQuantity?: number;
  packagingQuantity?: number;
}
