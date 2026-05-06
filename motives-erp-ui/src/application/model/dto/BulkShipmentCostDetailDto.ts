export interface BulkShipmentCostDetailDto {
  id?: number;
  bulkShipmentId?: number;
  bulkOrderNo?: string;
  invoiceNo?: string;
  shipDate?: string;
  shipQuantity?: number;
  bookingId?: number;
  bookingNo?: string;
  deliveryBookingFeeId?: number;
  feeType?: string;
  forwarderName?: string;
  currency?: string;
  shippingCostOriginal?: number;
  rate?: number;
  shippingCostUsd?: number;
  payerId?: number;
  payerName?: string;
}
