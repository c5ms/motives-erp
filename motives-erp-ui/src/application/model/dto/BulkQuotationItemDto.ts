export default interface BulkQuotationItemDto {
  id?: number;
  version?: number;
  quotationId?: number;
  no?: string;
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

