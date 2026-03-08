export interface DeliveryBookingQuery {
  no?: string;
  customerId?: number;
  goodType?: string;
  tradeMode?: string;
  createAtStart?: string;
  createAtEnd?: string;
  bulkOrderNo?: string;
  invoiceNo?: string;
}
