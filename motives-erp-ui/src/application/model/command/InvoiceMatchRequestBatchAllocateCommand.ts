export interface InvoiceMatchRequestBatchAllocateCommand {
  allocations?: Array<AllocationItem>;
}

export interface AllocationItem {
  materialBatchId?: number;
  invoiceId?: number;
  usedAmountWithTax?: number;
}
