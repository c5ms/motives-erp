import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type SalesOrderVo from "../vo/SalesOrderVo";

export default interface PurchaseSettlementItemDto {
  id?: number;
  settlementId?: number;
  salesOrderId?: number;
  settlementOrderId?: number;
  purchaseOrderItemId?: number;
  materialRequirementId?: number | null;
  salesOrderItemId?: number | null;
  quantity?: number | null;
  price?: number | null;
  settledQuantity?: number | null;
  supplierMaterial?: SupplierMaterialVo | null;
  salesOrder?: SalesOrderVo | null;
  adjustedPrice?: number | null;
  adjustedQuantity?: number | null;
  settlementOrderItemId?: number | null;
  adjustedRemark?: string | null;
}
