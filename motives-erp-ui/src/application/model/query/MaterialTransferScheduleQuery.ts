export interface MaterialTransferScheduleQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  deliveryDateFrom?: string;
  deliveryDateTo?: string;
  materialId?: number;
  sourceFactoryId?: number;
  targetFactoryId?: number;
  transferStatus?: string;
}
