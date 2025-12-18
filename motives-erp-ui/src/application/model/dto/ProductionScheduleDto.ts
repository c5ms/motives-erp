import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";

export default interface ProductionScheduleDto {
  id?: number;
  planId?: number;
  salesOrderId?: number;
  factoryId?: number;
  factory?: FactoryVo;
  salesOrder?: SalesOrderVo;
  quantity?: number;
  status?: string;
  deliveryDate?: string;
  fabricArrivalDate?: string;
  unitPrice?: number;
  currency?: string;
  totalAmount?: number;
  contractId?: number;
  contractNo?: string;
  contracted?: boolean;
  items?: ProductionScheduleItemDto[];
}
