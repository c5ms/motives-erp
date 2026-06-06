export interface ProductionScheduleVo {
  id?: number;
  requestId?: number;
  bulkOrderId?: number;
  factoryId?: number;
  factoryName?: string;
  customerId?: number;
  styleId?: number;
  scheduleQty?: number;
  deliveredQty?: number;
  deliveryDate?: string;
  firstWeekCapacity?: number;
  secondWeekCapacity?: number;
  actualCuttingDate?: string;
  materialReadyDate?: string;
  materialReleaseDate?: string;
  productionStartDate?: string;
  unitPrice?: number;
  currency?: string;
  productionAmount?: number;
  contractId?: number;
  contractNo?: string;
  status?: string;
  region?: string;
  materialCheckProgress?: string;
  isShipped?: boolean;
  producedQty?: number;
}