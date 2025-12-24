import type SupplierMaterialVo from "../vo/SupplierMaterialVo";

export interface PurchaseContractSummaryDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  supplierMaterialColor?: string;
  quantity?: number;
  price?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
}

