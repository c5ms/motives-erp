export interface TariffSettlementQuery {
  keyword?: string;
  status?: string;
  customerId?: number;
  no?: string;
  createAtStart?: string;
  createAtEnd?: string;
  settlementDateStart?: string;
  settlementDateEnd?: string;
}