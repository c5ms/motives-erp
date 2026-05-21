export interface LogisticsSettlementFeeDto {
  id?: number;
  version?: number;
  settlementId?: number;
  logisticsFeeId?: number;
  feeType?: string;
  currency?: string;
  expectedAmount?: number;
  actualAmount?: number;
  remark?: string;
  isCustom?: boolean;
  bookingFeeSettled?: boolean;
  settlementPaid?: boolean;
}
