import type FactoryVo from "../vo/FactoryVo";
import type MaterialVo from "../vo/MaterialVo";
import type ProductionScheduleVo from "../vo/ProductionScheduleVo";
import type FactoryMaterialRemainderItemDto from "./FactoryMaterialRemainderItemDto";

export default interface FactoryMaterialRemainderDto {
  id?: number;
  version?: number;
  factoryId?: number;
  factory?: FactoryVo;
  productionScheduleId?: number;
  productionSchedule?: ProductionScheduleVo;
  bulkOrderId?: number;
  materialId?: number;
  material?: MaterialVo;
  receiveQty?: number;
  consumeQty?: number;
  remainQty?: number;
  businessDescription?: string;
  factoryDescription?: string;
  actualBaseUnitQty?: number;
  actualPurchaseUnitQty?: number;
  status?: string;
  items?: FactoryMaterialRemainderItemDto[];
  createAt?: string;
  updateAt?: string;
}
