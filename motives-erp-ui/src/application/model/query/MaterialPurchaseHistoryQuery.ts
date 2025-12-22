export default interface MaterialPurchaseHistoryQuery {
  supplierId?: number;
  supplierMaterialId?: number;
  salesOrderId?: number;
  salesOrderItemId?: number;
  materialPurchaseOrderId?: number;
  startDate?: string;
  endDate?: string;
}
