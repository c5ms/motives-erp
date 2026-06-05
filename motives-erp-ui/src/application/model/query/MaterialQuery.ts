export interface MaterialQuery {
  id?: number;
  typeId?: string;
  supplierId?: number;
  customerId?: number;
  supplierArticle?: string;
  customerArticle?: string;
  internalArticle?: string;
  keyword?: string;
  status?: string;
  materialDevOrderId?: number;
  unboundOnly?: boolean;
  requireEnabledPrice?: boolean;
}
