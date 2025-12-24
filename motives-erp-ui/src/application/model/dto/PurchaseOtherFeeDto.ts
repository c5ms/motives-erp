import type SalesOrderVo from "../vo/SalesOrderVo";

export interface PurchaseOtherFeeDto {
  id?: number;
  version?: number;
  salesOrderId?: number;
  purchaseContractId?: number;
  feeType?: string;
  otherFee?: number;
  otherFeeDesc?: string;
  salesOrderNo?: string;
  salesOrder?: SalesOrderVo;
}

