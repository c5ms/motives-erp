export interface PurchaseOrderQuery {
  supplierId?: number;
  customerId?: number;
  materialCategory?: string;
  isCustomerSpecified?: boolean;
  purpose?: string;
  companyId?: number;
  status?: string;
  no?: string;
  hasReceipt?: boolean;
}
