export interface MaterialTransferScheduleQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  materialId?: number;
  sourceFactoryId?: number;
  targetFactoryId?: number;
  transferStatus?: string;
  styleId?: number;
}
