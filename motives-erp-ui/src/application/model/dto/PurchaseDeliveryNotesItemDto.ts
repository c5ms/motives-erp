import type SupplierMaterialVo from "../vo/SupplierMaterialVo";

export default interface PurchaseDeliveryNotesItemDto {
  id?: number;
  version?: number;
  purchaseContractItemId?: number;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  supplierProductNo?: string;
  color?: string;
  specification?: string;
  composition?: string;
  baseQty?: number;
  qty?: number;
  conversionRate?: number;
  remark?: string;
}

