export interface PurchaseOtherFeeDto {
  id?: number;
  version?: number;
  salesOrderId?: number;
  purchaseContractId?: number;
  feeType?: string;
  otherFee?: number;
  otherFeeDesc?: string;
  status?: string;
  salesOrderNo?: string;
}

