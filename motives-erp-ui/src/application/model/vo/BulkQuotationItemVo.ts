export default interface BulkQuotationItemVo {
  id?: number;
  quotationNo?: string;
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

