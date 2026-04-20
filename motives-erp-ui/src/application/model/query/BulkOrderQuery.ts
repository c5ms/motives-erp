export interface BulkOrderQuery {
  no?: string;
  po?: string;
  customerId?: number;
  status?: string;
  styleId?: number;
  factoryId?: number;
  scheduleStatus?: string;
  productionStatus?: string;
}
