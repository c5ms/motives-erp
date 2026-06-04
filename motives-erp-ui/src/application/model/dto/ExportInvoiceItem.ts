export interface ExportInvoiceItem {
  id?: number;
  exportInvoiceId?: number;
  itemNo?: number;
  descriptionEn?: string;
  width?: string;
  composition?: string;
  hsCode?: string;
  originCountry?: string;
  purchaseMode?: string;
  quantity?: number;
  unitEn?: string;
  unitPrice?: number;
  totalPrice?: number;
  goodsNameCn?: string;
  unitCn?: string;
  domesticSource?: string;
  materialShipmentId?: number;
  bulkShipmentId?: number;
  po?: string;
  poItem?: string;
}