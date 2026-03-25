export interface PurchaseSettlementQuery {
  purchaseId?: number;
  purchaseContractNo?: string;
  supplierId?: number;
  type?: Array<string>;
  status?: string;
}