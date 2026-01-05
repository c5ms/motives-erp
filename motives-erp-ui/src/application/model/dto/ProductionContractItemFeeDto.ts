import type BulkOrderVo from "../vo/BulkOrderVo";

export default interface ProductionContractItemFeeDto {
  id?: number;
  version?: number;
  bulkOrderId?: number;
  productionContractId?: number;
  productionContractItemId?: number;
  feeType?: string;
  amount?: number;
  remark?: string;
  bulkOrderNo?: string;
  bulkOrder?: BulkOrderVo;
}
