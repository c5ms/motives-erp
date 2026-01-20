import type ProductionScheduleVo from "../vo/ProductionScheduleVo";

export default interface FactoryMaterialRemainderDto {
  id?: number;
  version?: number;
  productionScheduleId?: number;
  productionSchedule?: ProductionScheduleVo;
  bulkOrderId?: number;
  status?: string;
}
