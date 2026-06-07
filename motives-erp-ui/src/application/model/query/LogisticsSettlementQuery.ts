export interface LogisticsSettlementQuery {
  no?: string;
  status?: string;
  payerId?: number;
  payeeId?: number;
  bulkShipmentOrderId?: number;
  bulkShipmentOrderNo?: string;
  currency?: string;
}
