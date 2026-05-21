export interface BulkShipmentCostDetailDto {
  id?: number;
  bulkShipmentId?: number;
  bulkOrderNo?: string;
  invoiceNo?: string;
  shipDate?: string;
  shipQuantity?: number;
  acceptanceId?: number;
  acceptanceNo?: string;
  logisticsFeeId?: number;
  feeType?: string;
  forwarderName?: string;
  currency?: string;
  shippingCostOriginal?: number;
  rate?: number;
  shippingCostUsd?: number;
  payerId?: number;
  payerName?: string;
}
