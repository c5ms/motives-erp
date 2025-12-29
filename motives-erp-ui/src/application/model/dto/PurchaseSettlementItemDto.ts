import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type BulkOrderVo from "../vo/BulkOrderVo.ts";

export default interface PurchaseSettlementItemDto {
  id?: number;
  settlementId?: number;
  salesOrderId?: number;
  settlementOrderId?: number;
  purchaseItemId?: number;
  quantity?: number | null;
  price?: number | null;
  settledQuantity?: number | null;
  supplierMaterial?: SupplierMaterialVo | null;
  salesOrder?: BulkOrderVo | null;
  adjustedPrice?: number | null;
  adjustedQuantity?: number | null;
  settlementOrderItemId?: number | null;
  adjustedRemark?: string | null;
}
