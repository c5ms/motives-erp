import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type CustomerVo from "../vo/CustomerVo.ts";
import type FactoryVo from "../vo/FactoryVo.ts";
import type ProductionScheduleVo from "../vo/ProductionScheduleVo.ts";
import type ProductionMaterialReturnItemDto from "./ProductionMaterialReturnItemDto.ts";

export default interface ProductionMaterialReturnDto {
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
