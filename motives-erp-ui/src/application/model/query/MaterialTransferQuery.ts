export interface MaterialTransferQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  inventoryTransferOrderId?: number;
  materialId?: number;
  sourceFactoryId?: number;
  targetFactoryId?: number;
}