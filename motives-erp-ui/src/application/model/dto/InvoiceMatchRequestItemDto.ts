export interface InvoiceMatchRequestItemInvoiceUsageDetailDto {
  invoiceId?: number;
  usedAmountWithTax?: number;
}

export interface InvoiceMatchRequestItemDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  materialPurchaseReceiptItemId?: number;
  materialPurchaseReceiptId?: number;
  materialPurchaseSettlementId?: number;
  invoiceDetails?: InvoiceMatchRequestItemInvoiceUsageDetailDto[];
}
