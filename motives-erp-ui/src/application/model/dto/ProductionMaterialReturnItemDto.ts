import type { MaterialVo } from "../vo/MaterialVo"

export interface ProductionMaterialReturnItemDto {
  id?: number;
  inventoryId?: number;
  materialId?: number;
  material?: MaterialVo;
  receivedQty?: number;
  expectedConsumeQty?: number;
  expectedRemainQty?: number;
  actualRemainQty?: number;
  actualConsumeQty?: number;
  businessRemark?: string;
  factoryRemark?: string;
}
