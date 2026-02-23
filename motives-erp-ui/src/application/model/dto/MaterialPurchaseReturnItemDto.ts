import type { BulkOrderVo } from "../vo/BulkOrderVo";
import type { FactoryVo } from "../vo/FactoryVo";
import type { MaterialPurchaseVo } from "../vo/MaterialPurchaseVo";
import type { MaterialVo } from "../vo/MaterialVo";
import type { SupplierVo } from "../vo/SupplierVo";

export interface MaterialPurchaseReturnItemDto {
  id?: number;
  version?: number;
  receiptItemId?: number;
  purchaseId?: number;
  materialId?: number;
  material?: MaterialVo;
  supplierId?: number;
  supplier?: SupplierVo;
  receiveFactoryId?: number;
  receiveFactory?: FactoryVo;
  returnQty?: number;
  receiveQty?: number;
  returnedQty?: number;
  returnableQty?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  bulkMaterialId?: number;
  purchase?: MaterialPurchaseVo;
}
