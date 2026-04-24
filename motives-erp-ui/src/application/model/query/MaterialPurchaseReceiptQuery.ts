export interface MaterialPurchaseReceiptQuery {
  no?: string;
  keyword?: string;
  status?: string;
  isSettled?: boolean;
  bulkOrderNo?: string;
  styleId?: number;
  supplierId?: number;
  receiveDateStart?: string;
  receiveDateEnd?: string;
  effectiveOnly?: boolean;
}
