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

  // readonly fields (from schedule / order)
  quantity?: number;
  deliveryDate?: string;

  // editable fields
  trademark?: string;
  grossWeight?: number;
  netWeight?: number;
  boxes?: number;
  length?: number;
  width?: number;
  height?: number;
  volume?: number;
  remark?: string;
}

