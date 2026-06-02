export interface ExportOrderQuery {
  no?: string;
  bulkOrderNo?: string;
  invoiceNo?: string;
  buyerCustomerId?: number;
  finalCustomerId?: number;
  portOfLoading?: string;
  portOfDestination?: string;
  exportDateFrom?: string;
  exportDateTo?: string;
  status?: string;
  exportProgress?: string;
}
