import type BulkOrderVo from "./BulkOrderVo";
import type SupplierMaterialVo from "./SupplierMaterialVo";

export default interface PurchaseContractItemVo {
  id?: number;
  purchaseContractId?: number;
  scheduleId?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  quantity?: number;
  price?: number;
}

