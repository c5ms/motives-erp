import type SalesOrderVo from "../vo/SalesOrderVo";

export interface PurchaseContractItemFeeDto {
  id?: number;
  version?: number;
  salesOrderId?: number;
  purchaseContractId?: number;
  purchaseContractItemId?: number;
  feeType?: string;
  amount?: number;
  otherFeeDesc?: string;
  salesOrderNo?: string;
  salesOrder?: SalesOrderVo;
}

