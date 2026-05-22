export interface ExportOrderQuery {
  no?: string;
  bulkOrderNo?: string;
  invoiceNo?: string;
  customerId?: number;
  portOfLoading?: string;
  portOfDestination?: string;
  deliveryDateFrom?: string;
  deliveryDateTo?: string;
  status?: string;
  customsProgress?: string;
}
