import type ProductionPlanVo from "@/application/model/vo/ProductionPlanVo.ts";
import type ProductionScheduleVo from "@/application/model/vo/ProductionScheduleVo.ts";
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";
import type ProductionReportItemDto from "@/application/model/dto/ProductionReportItemDto.ts";

export default interface ProductionReportDto {
  id?: number;
  reportDate?: string;
  planId?: number;
  plan?: ProductionPlanVo;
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
  remark?: string;
  quantity?: number;
  defectiveQuantity?: number;
  materialReleaseDate?: string;
  productionStartDate?: string;
  productionTeam?: string;
  registeredCount?: number;
  attendanceCount?: number;
  cuttingQuantity?: number;
  onlineQuantity?: number;
  offlineQuantity?: number;
  finishedQuantity?: number;
  ironingQuantity?: number;
  packagingQuantity?: number;
  items?: ProductionReportItemDto[];
}
