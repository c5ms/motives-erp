export interface PurchaseSettlementPickReceiptItemQuery {
  supplierId?: number;
  contractNo?: string;
  receiptNo?: string;
  settlementNo?: string;
  materialKeyword?: string;
  excludeItemIds?: Array<number>;
}
