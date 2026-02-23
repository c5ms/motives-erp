import type { BulkOrderVo } from "../vo/BulkOrderVo"

export interface MaterialPurchaseContractFeeDto {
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
