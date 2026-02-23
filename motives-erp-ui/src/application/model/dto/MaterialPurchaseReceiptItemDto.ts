import type { BulkOrderVo } from "../vo/BulkOrderVo";
import type { FactoryVo } from "../vo/FactoryVo";
import type { MaterialVo } from "../vo/MaterialVo";
import type { SupplierVo } from "../vo/SupplierVo";
import type { MaterialPurchaseVo } from "../vo/MaterialPurchaseVo"

export interface MaterialPurchaseReceiptItemDto {
  id?: number;
  version?: number;
  purchaseId?: number;
  materialId?: number;
  material?: MaterialVo;
  supplierId?: number;
  supplier?: SupplierVo;
  receiveFactoryId?: number;
  receiveFactory?: FactoryVo;
  receiveQty?: number;
  returnedQty?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  bulkMaterialId?: number;
  remark?: string;
  isFinal?: boolean;
  purchase?: MaterialPurchaseVo;
}
