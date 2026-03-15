export interface MaterialTransferQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  materialId?: number;
  sourceFactoryId?: number;
  targetFactoryId?: number;
}