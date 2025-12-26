import type SalesOrderVo from "../vo/SalesOrderVo";
import type SupplierMaterialVo from "../vo/SupplierMaterialVo";

export interface PurchaseContractItemDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  scheduleId?: number;
  salesOrderId?: number;
  salesOrder?: SalesOrderVo;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  fees?: PurchaseContractItemFeeDto[];
  quantity?: number;
  price?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  extraFeeAmount?: number;
  deliveryDate?: string;
}

