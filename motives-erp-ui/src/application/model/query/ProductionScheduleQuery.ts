export interface ProductionScheduleQuery {
  factoryId?: number;
  salesOrderId?: number;
  status?: string;
  contracted?: boolean;
  contractId?: number;
}
