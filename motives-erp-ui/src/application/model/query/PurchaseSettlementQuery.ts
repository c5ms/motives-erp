export interface PurchaseSettlementQuery {
  purchaseId?: number;
  purchaseContractNo?: string;
  type?: Array<string>;
  status?: string;
}