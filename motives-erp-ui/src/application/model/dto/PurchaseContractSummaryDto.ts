import type SupplierMaterialVo from "../vo/SupplierMaterialVo";

export interface PurchaseContractSummaryDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  quantity?: number;
  price?: number;
  unitLabel?: string;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
}

