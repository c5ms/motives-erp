export interface QuotationItemDto {
  id?: number;
  version?: number;
  color?: string;
  qty?: number;
  unitCost?: number;
  unitPrice?: number;
  gp?: number;
  currency?: string;
  isReturn?: boolean;
  incoterms?: string;
  remark?: string;
}

