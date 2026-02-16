import type InventoryDto from "./InventoryDto";
import type CustomerVo from "../vo/CustomerVo";
import type BulkOrderVo from "../vo/BulkOrderVo";
import type MaterialPurchaseOrderVo from "../vo/MaterialPurchaseOrderVo";
import type MaterialVo from "../vo/MaterialVo";

export default interface InventoryTransferOrderItemDto {
  id?: number;
  sourceInventoryId?: number;
  sourceInventory?: InventoryDto;
  targetInventoryId?: number;
  targetInventory?: InventoryDto;
  materialTransferId?: number;
  customerId?: number;
  customer?: CustomerVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  purchaseOrderId?: number;
  preparation?: MaterialPurchaseOrderVo;
  materialId?: number;
  material?: MaterialVo;
  styleNo?: string;
  quantity?: number;
}
