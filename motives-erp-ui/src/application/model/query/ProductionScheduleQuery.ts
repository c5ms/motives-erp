export interface ProductionScheduleQuery {
  factoryId?: number;
  customerId?: number;
  styleId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  po?: string;
  status?: string;
  region?: string;
  contractId?: number;
}
