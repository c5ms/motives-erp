export default interface MaterialTransferQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  deliveryDateFrom?: string;
  deliveryDateTo?: string;
  inventoryTransferOrderId?: number;
  materialId?: number;
  sourceFactoryId?: number;
  targetFactoryId?: number;
}

