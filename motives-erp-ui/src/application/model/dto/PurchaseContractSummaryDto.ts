import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type MaterialVo from "../vo/MaterialVo";
import type BulkOrderVo from "../vo/BulkOrderVo.ts";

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
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  deliveryDate?: string;
  unitLabel?: string;
}

