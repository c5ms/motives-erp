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
  /** 订舱费用是否已结算（仅订舱来源行） */
  bookingFeeSettled?: boolean | null;
  /** 所属结算单是否已付款 */
  settlementPaid?: boolean;
}
