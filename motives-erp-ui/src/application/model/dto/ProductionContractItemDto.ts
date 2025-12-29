import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import type ProductionScheduleVo from "@/application/model/vo/ProductionScheduleVo.ts";

export default interface ProductionContractItemDto {
  id?: number;
  version?: number;
  scheduleId: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  unitPrice?: number;
  currency?: string;
  quantity?: number;
  totalAmount?: number;
  schedule?: ProductionScheduleVo;
}
