import type FactoryVo from "../vo/FactoryVo";
import type MaterialVo from "../vo/MaterialVo";

export default interface MaterialTransferDto {
  id?: number;
  requestId?: number;
  materialId?: number;
  material?: MaterialVo;
  inventoryId?: number;
  transferQty?: number;
  effectiveQty?: number;
  receivedQty?: number;
  deliveryDate?: string;
  originalFactoryId?: number;
  originalFactory?: FactoryVo;
  receiveFactoryId?: number;
  receiveFactory?: FactoryVo;
  remark?: string;
}
