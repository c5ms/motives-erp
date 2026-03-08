export interface DeliverySettlementQuery {
  deliveryId?: number;
  type?: Array<string>;
  status?: string;
  customerId?: number;
  bulkOrderNo?: string;
  invoiceNo?: string;
}
