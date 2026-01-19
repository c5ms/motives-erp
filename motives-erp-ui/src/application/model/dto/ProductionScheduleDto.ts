import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import type CustomerVo from "@/application/model/vo/CustomerVo.ts";

export default interface ProductionScheduleDto {
  id?: number;
  planId?: number;
  bulkOrderId?: number;
  factoryId?: number;
  factory?: FactoryVo;
  customerId?: number;
  customer?: CustomerVo;
  bulkOrder?: BulkOrderVo;
  quantity?: number;
  produced?: number;
  deliveryDate?: string;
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
  materialRemainderStatus?: string;
  isCompleted?: boolean;
  items?: ProductionScheduleItemDto[];
}
