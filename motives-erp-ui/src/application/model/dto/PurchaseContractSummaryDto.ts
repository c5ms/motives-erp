import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type MaterialVo from "../vo/MaterialVo";
import type SalesOrderVo from "../vo/SalesOrderVo";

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
  salesOrderId?: number;
  salesOrder?: SalesOrderVo;
  deliveryDate?: string;
  unitLabel?: string;
}

