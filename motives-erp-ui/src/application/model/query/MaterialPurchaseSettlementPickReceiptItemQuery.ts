export interface MaterialPurchaseSettlementPickReceiptItemQuery {
  supplierId?: number;
  contractNo?: string;
  receiptNo?: string;
  settlementNo?: string;
  materialKeyword?: string;
  excludeItemIds?: number[];
}

