export interface DeliveryBookingFeeAllocationDto {
  id?: number;
  deliveryBookingId?: number;
  deliveryBookingFeeId?: number;
  feeType?: string;
  bulkShipmentId?: number;
  materialShipmentId?: number;
  invoiceNo?: string;
  currency?: string;
  allocatedAmount?: number;
  forwarderName?: string;
}
