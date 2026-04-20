export interface MaterialPurchaseContractQuery {
  supplierId?: number;
  customerId?: number;
  materialCategory?: string;
  isCustomerSpecified?: boolean;
  purpose?: string;
  companyId?: number;
  status?: string;
  settlementStatus?: string;
  no?: string;
}
