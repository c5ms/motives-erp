export interface PurchaseScheduleQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  status?: string;
  styleId?: number;
  positionId?: number;
  positionIds?: Array<number>;
}
