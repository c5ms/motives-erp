import type MaterialPurchaseItemVo  from "../vo/MaterialPurchaseItemVo";
import type SupplierMaterialVo from "../vo/SupplierMaterialVo";

export default interface MaterialDeliveryNotesItemDto {
  id?: number;
  version?: number;
  materialPurchaseItemId?: number;
  materialPurchaseItem?: MaterialPurchaseItemVo;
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

