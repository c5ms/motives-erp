export interface DeliveryBookingSettlementFeeDto {
  id?: number;
  version?: number;
  settlementId?: number;
  deliveryBookingFeeId?: number;
  feeType?: string;
  currency?: string;
  expectedAmount?: number;
  actualAmount?: number;
  remark?: string;
  isCustom?: boolean;
  bookingFeeSettled?: boolean;
  settlementPaid?: boolean;
}
