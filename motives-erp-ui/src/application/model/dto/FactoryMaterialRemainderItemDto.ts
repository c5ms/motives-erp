import type MaterialVo from "../vo/MaterialVo";

export default interface FactoryMaterialRemainderItemDto {
  id?: number;
  version?: number;
  inventoryId?: number;
  materialId?: number;
  material?: MaterialVo;
  receiveQty?: number;
}
