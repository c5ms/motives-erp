import type BulkOrderVo from "../vo/BulkOrderVo";
import type MaterialVo from "../vo/MaterialVo";
import type SupplierVo from "../vo/SupplierVo";
import type MaterialPurchaseVo from "../vo/MaterialPurchaseVo.ts";

export default interface ProductionMaterialReceiptItemDto {
  id?: number;
  version?: number;
  purchaseId?: number;
  materialId?: number;
  material?: MaterialVo;
  supplierId?: number;
  supplier?: SupplierVo;
  receiveQty?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  bulkMaterialId?: number;
  remark?: string;
  purchase?: MaterialPurchaseVo;
}
