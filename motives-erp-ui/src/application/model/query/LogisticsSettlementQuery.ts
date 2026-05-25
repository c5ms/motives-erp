export interface LogisticsSettlementQuery {
  no?: string;
  status?: string;
  payerId?: number;
  payeeId?: number;
  logisticsAcceptanceId?: number;
  logisticsAcceptanceNo?: string;
  currency?: string;
}
