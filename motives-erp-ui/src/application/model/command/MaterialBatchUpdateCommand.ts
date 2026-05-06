export interface MaterialBatchUpdateCommand {
  receiptId?: number;
  items?: Array<BatchItem>;
}

export interface BatchItem {
  id?: number;
  expectedQty?: number;
  dispatchQty?: number;
  receiveQty?: number;
  remark?: string;
}
