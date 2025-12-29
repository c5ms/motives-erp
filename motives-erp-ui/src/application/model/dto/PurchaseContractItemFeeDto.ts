import type BulkOrderVo from "../vo/BulkOrderVo.ts";

export interface PurchaseContractItemFeeDto {
  id?: number;
  version?: number;
  bulkOrderId?: number;
  purchaseContractId?: number;
  purchaseContractItemId?: number;
  feeType?: string;
  amount?: number;
  otherFeeDesc?: string;
  bulkOrderNo?: string;
  bulkOrder?: BulkOrderVo;
}

