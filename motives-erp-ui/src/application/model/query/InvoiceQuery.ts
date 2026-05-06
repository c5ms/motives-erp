export interface InvoiceQuery {
  invoiceNo?: string;
  buyName?: string;
  sellName?: string;
  excludeIds?: Array<number>;
  status?: string;
  surplusPositiveOnly?: boolean;
}
