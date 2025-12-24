import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type MaterialVo from "../vo/MaterialVo";

export interface PurchaseContractSummaryDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  materialId?: number;
  material?: MaterialVo;
  supplierMaterialColor?: string;
  supplierMaterialSize?: string;
  quantity?: number;
  price?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
}

