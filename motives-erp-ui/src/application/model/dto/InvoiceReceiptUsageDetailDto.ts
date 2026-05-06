export interface InvoiceReceiptUsageDetailDto {
  settlementId?: number;
  materialReceiptId?: number;
  materialBatchId?: number;
  usedAmountWithTax?: number;
  createAt?: string;
  settlementNo?: string;
  materialReceiptNo?: string;
  supplierName?: string;
}
