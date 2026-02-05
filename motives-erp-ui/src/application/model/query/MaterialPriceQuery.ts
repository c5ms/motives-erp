export default interface MaterialPriceQuery {
  materialId?: number;
  type?: string;
  supplierProductNo?: string;
  internalArticle?: string;
  supplierId?: number;
  status?: string;
  purchaseCurrency?: string;
  specialPrice?: boolean;
  exclusive?: boolean;
  invoiceName?: string;
}
