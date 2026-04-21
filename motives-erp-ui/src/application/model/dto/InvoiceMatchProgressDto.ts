export type InvoiceMatchStatus = 'BALANCED' | 'SURPLUS' | 'DEFICIT';

export interface InvoiceMatchProgressDto {
  invoiceTotalAmount?: number;
  settlementTotalAmount?: number;
  matchedInvoiceTotalAmount?: number;
  unmatchedAmount?: number;
  invoiceSurplusAmount?: number;
  progressPercent?: number;
  status?: InvoiceMatchStatus;
}
