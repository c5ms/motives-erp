export interface DeliveryBookingSettlementQuery {
  no?: string;
  status?: string;
  payerId?: number;
  payeeId?: number;
  deliveryBookingId?: number;
  deliveryBookingNo?: string;
  currency?: string;
}
