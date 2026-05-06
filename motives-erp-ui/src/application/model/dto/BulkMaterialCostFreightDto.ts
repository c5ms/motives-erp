export interface BulkMaterialCostFreightDto {
  id?: number;
  materialCostId?: number;
  materialShipmentId?: number;
  materialShipmentNo?: string;
  deliveryBookingFeeId?: number;
  feeType?: string;
  currency?: string;
  allocatedAmountOriginal?: number;
  allocatedAmountUsd?: number;
  payerId?: number;
  payerName?: string;
  deliveryBookingNo?: string;
  materialReceiptNo?: string;
}
