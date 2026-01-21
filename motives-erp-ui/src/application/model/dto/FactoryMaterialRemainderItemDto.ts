import type MaterialVo from "../vo/MaterialVo";

export default interface FactoryMaterialRemainderItemDto {
  id?: number;
  version?: number;
  inventoryId?: number;
  materialId?: number;
  material?: MaterialVo;
  receiveQty?: number;
  consumeQty?: number;
  remainQty?: number;
  actualBaseUnitQty?: number;
  actualPurchaseUnitQty?: number;
  businessDescription?: string;
  factoryDescription?: string;
}
