export interface BulkQuotationDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customerName?: string;
  season?: string;
  styleNo?: string;
  productName?: string;
  attachment?: string;
  remark?: string;
  quotationRound?: number;
  status?: string;
  color?: string;
  qty?: number;
  unitCost?: number;
  unitPrice?: number;
  gp?: number;
  currency?: string;
  isReturn?: boolean;
  incoterms?: string;
  createAt?: string;
  updateAt?: string;
}
