export interface AvailableShipmentQuery {
  companyId?: number;
  outboundFactoryId?: number;
  no?: string;
  invoiceNo?: string;
  customerId?: number;
  styleId?: number;
  shipDateStart?: string;
  shipDateEnd?: string;
  isSettled?: boolean;
  isCost?: boolean;
  materialCounterpartStatus?: string;
  garmentInvoiceStatus?: string;
}
