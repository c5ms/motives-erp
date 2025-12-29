import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type PurchaseContractItemVo from "../vo/PurchaseContractItemVo";

export interface PurchaseShipmentItemDto {
  id?: number;
  version?: number;
  purchaseShipmentId?: number;
  purchaseContractItemId?: number;
  purchaseContractItem?: PurchaseContractItemVo;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  qty?: number;
  remark?: string;
}

