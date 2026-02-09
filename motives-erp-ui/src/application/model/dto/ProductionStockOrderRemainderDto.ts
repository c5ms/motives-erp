import type ProductionScheduleVo from "../vo/ProductionScheduleVo";
import type BulkOrderVo from "../vo/BulkOrderVo";

export default interface ProductionStockOrderRemainderDto {
  id?: number;
  version?: number;
  productionScheduleId?: number;
  productionSchedule?: ProductionScheduleVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  /** 本次出运数量（来源于大货出运明细） */
  shipmentQty?: number;
  status?: string;
}
