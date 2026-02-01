import type BulkOrderVo from "../vo/BulkOrderVo.ts";

export interface MaterialPurchaseContractItemFeeDto {
  id?: number;
  version?: number;
  bulkOrderId?: number;
  purchaseContractId?: number;
  purchaseContractItemId?: number;
  feeType?: string;
  amount?: number;
  remark?: string;
  bulkOrderNo?: string;
  bulkOrder?: BulkOrderVo;
}

