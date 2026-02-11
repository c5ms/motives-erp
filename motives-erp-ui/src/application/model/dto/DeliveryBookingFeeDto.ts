export default interface DeliveryBookingFeeDto {
  id?: number;
  version?: number;
  deliveryBookingId?: number;
  feeType?: string;
  expectedAmount?: number;
  actualAmount?: number;
  remark?: string;
}
