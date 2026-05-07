export interface ProductionScheduleQuery {
  factoryId?: number;
  customerId?: number;
  styleId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  po?: string;
  contractStatus?: string;
  status?: string;
  region?: string;
  contractId?: number;
}
