export interface DeliveryBookingCreateCommand {
  customerId?: number;
  goodType?: string;
  tradeMode?: string;
  buyerId?: number;
  sellerId?: number;
}
