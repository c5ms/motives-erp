export interface DeliveryRequestQuery {
  no?: string;
  tradeMode?: string;
  bulkOrderNo?: string;
  invoiceNo?: string;
  customerId?: number;
  portOfLoading?: string;
  portOfDestination?: string;
  shipDateFrom?: string;
  shipDateTo?: string;
  status?: string;
  goodType?: string;
  customsDeclarationId?: number;
  customsStatus?: string;
  deliveryStatus?: string;
}
