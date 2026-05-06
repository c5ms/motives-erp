export interface LogisticsBillRequestItemImportDto {
  feeType?: string;
  accountNo?: string;
  productName?: string;
  waybillNo?: string;
  handler?: string;
  businessDate?: string;
  sender?: string;
  origin?: string;
  senderReference?: string;
  senderCompany?: string;
  receiver?: string;
  destination?: string;
  receiverCompany?: string;
  chargeWeight?: string;
  actualWeight?: string;
  volume?: string;
  quantity?: number;
  freightAmount?: number;
  remoteFee?: number;
  oversizeFee?: number;
  otherFee?: number;
  settleAmount?: number;
}
