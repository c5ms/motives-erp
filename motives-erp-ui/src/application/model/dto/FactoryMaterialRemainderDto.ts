import type ProductionScheduleVo from "../vo/ProductionScheduleVo";
import type BulkOrderVo from "../vo/BulkOrderVo";

export default interface FactoryMaterialRemainderDto {
  id?: number;
  version?: number;
  productionScheduleId?: number;
  productionSchedule?: ProductionScheduleVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  status?: string;
}
