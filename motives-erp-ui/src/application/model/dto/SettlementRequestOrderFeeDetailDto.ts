export interface SettlementRequestOrderFeeDetailDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  settlementOrderId?: number;
  settlementOrderItemId?: number;
  bulkOrderId?: number;
  name?: string;
  type?: string;
  fee?: number;
  remark?: string;
}