export interface MaterialPurchaseReceiptQuery {
  no?: string;
  keyword?: string;
  receiveDateStart?: string;
  receiveDateEnd?: string;
  status?: string;
  bulkOrderNo?: string;
  styleId?: number;
  supplierId?: number;
}