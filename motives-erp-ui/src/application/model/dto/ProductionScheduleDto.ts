import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";

export default interface ProductionScheduleDto {
  id?: number;
  planId?: number;
  bulkOrderId?: number;
  factoryId?: number;
  factory?: FactoryVo;
  bulkOrder?: BulkOrderVo;
  quantity?: number;
  deliveryDate?: string;
  fabricArrivalDate?: string;
  actualCuttingDate?: string;
  materialReadyDate?: string;
  materialReleaseDate?: string;
  productionStartDate?: string;
  firstWeekCapacity?: number;
  secondWeekCapacity?: number;
  unitPrice?: number;
  currency?: string;
  totalAmount?: number;
  contractId?: number;
  contractNo?: string;
  contractStatus?: string;
  items?: ProductionScheduleItemDto[];
}
