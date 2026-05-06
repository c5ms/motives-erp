export interface InvoiceMatchProgressDto {
  invoiceTotalAmount?: number;
  settlementTotalAmount?: number;
  matchedInvoiceTotalAmount?: number;
  unmatchedAmount?: number;
  invoiceSurplusAmount?: number;
  progressPercent?: number;
  status?: string;
}
