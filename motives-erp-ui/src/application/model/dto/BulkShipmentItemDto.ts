import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";
import type ProductionScheduleVo from "@/application/model/vo/ProductionScheduleVo.ts";

export default interface BulkShipmentItemDto {
  id?: number;

  bulkShipmentId?: number;

  productionScheduleId?: number;
  productionSchedule?: ProductionScheduleVo;

  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;

  factoryId?: number;
  factory?: FactoryVo;

  /** 客户走货船期 */
  customerShipDate?: string;

  quantity?: number;
  grossWeight?: number;
  netWeight?: number;
  packingPacking?: string;
  remark?: string;
}
