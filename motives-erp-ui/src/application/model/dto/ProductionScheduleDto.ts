import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";

export default interface ProductionScheduleDto {
  id?: number;
  planId?: number;
  factoryId?: number;
  factory?: FactoryVo;
  quantity?: number;
  status?: string;
  items?: ProductionScheduleItemDto[];
}
