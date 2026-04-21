export interface InvoiceMatchRequestBatchAllocateCommand {
  allocations?: Array<{
    materialPurchaseReceiptItemId: number;
    invoiceId: number;
    usedAmountWithTax: number;
  }>;
}
