export interface ProductionSettlementQuery {
  productionId?: number;
  productionContractNo?: string;
  type?: Array<string>;
  status?: string;
}