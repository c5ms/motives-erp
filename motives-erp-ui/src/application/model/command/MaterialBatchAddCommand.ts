export interface MaterialBatchAddCommand {
  receiptId?: number;
  purchaseOrderEntryId?: number;
  items?: Array<BatchItem>;
}

export interface BatchItem {
  productionMaterialRequestId?: number;
  dispatchQty?: number;
}
