export interface LogisticsSettlementQuery {
  no?: string;
  status?: string;
  payerId?: number;
  payeeId?: number;
  shipmentOrderId?: number;
  shipmentOrderNo?: string;
  currency?: string;
}
