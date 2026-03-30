export interface InvoiceReceiptUsageDetailDto {
  materialPurchaseSettlementId?: number;
  materialPurchaseReceiptId?: number;
  materialPurchaseReceiptItemId?: number;
  usedAmountWithTax?: number;
  createAt?: string;
  settlementNo?: string;
  receiptNo?: string;
  supplierName?: string;
}

