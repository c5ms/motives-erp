import type { BulkOrderVo } from "@/application/model/vo/BulkOrderVo"
import type { ProductionScheduleVo } from "@/application/model/vo/ProductionScheduleVo"
import type { ProductionContractItemFeeDto } from "@/application/model/dto/ProductionContractItemFeeDto.ts";

export interface ProductionContractItemDto {
  id?: number;
  version?: number;
  scheduleId: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  unitPrice?: number;
  quantity?: number;
  totalAmount?: number;
  extraAmount?: number;
  schedule?: ProductionScheduleVo;
  fees?: ProductionContractItemFeeDto[];
}
