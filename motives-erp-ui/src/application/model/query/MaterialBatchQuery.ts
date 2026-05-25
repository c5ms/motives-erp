export interface MaterialBatchQuery {
  materialReceiptNo?: string;
  purchaseOrderNo?: string;
  bulkOrderNo?: string;
  materialId?: number;
  supplierId?: number;
  customerId?: number;
  receiveFactoryId?: number;
  companyId?: number;
  styleId?: number;
  settlementProgress?: string;
  invoiceProgress?: string;
  shipmentProgress?: string;
  customsProgress?: string;
  receiveStatus?: string;
}
