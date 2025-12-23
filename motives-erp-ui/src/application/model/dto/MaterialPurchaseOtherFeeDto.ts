export default interface MaterialPurchaseOtherFeeDto {
  id?: number;
  version?: number;
  salesOrderId?: number;
  materialPurchaseOrderId?: number;
  materialPurchaseContractId?: number;
  feeType?: string;
  otherFee?: number;
  otherFeeDesc?: string;
  status?: string;
  salesOrderNo?: string;
}

