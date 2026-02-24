export interface DeliveryBookingFeeDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  deliveryBookingId?: number;
  feeType?: string;
  expectedAmount?: number;
  actualAmount?: number;
  remark?: string;
}