import type BulkOrderVo from "./BulkOrderVo";

export default interface PurchaseContractItemVo {
  id?: number;
  purchaseContractId?: number;
  scheduleId?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
}

