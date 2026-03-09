export interface ShareLogisticsBillImportDto {
  waybillNo?: string;
  businessDate?: string;
  origin?: string;
  destination?: string;
  sender?: string;
  receiver?: string;
  chargeWeight?: string;
  actualWeight?: string;
  volume?: string;
  quantity?: number;
  feeType?: string;
  originalAmount?: number;
  discountAmount?: number;
  settleAmount?: number;
}