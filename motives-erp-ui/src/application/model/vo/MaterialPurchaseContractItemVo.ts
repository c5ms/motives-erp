import type BulkOrderVo from "./BulkOrderVo";

export default interface MaterialPurchaseContractItemVo {
  id?: number;
  purchaseContractId?: number;
  purchaseId?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
}

