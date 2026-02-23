import type { BulkOrderVo } from "../vo/BulkOrderVo"
import type { CustomerVo } from "../vo/CustomerVo"
import type { FactoryVo } from "../vo/FactoryVo"
import type { ProductionScheduleVo } from "../vo/ProductionScheduleVo"
import type { ProductionMaterialReturnItemDto } from "./ProductionMaterialReturnItemDto.ts";

export interface ProductionMaterialReturnDto {
  id?: number;
  no?: string;
  factoryId?: number;
  factory?: FactoryVo;
  customerId?: number;
  customer?: CustomerVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  productionScheduleId?: number;
  productionSchedule?: ProductionScheduleVo;
  status?: string;
  items?: ProductionMaterialReturnItemDto[];
}
