export default interface SettlementRequestOrderFeeDetailDto {
  id?: number;
  version?: number;
  settlementOrderId?: number;
  settlementOrderItemId?: number;
  bulkOrderId?: number;
  name?: string;
  type?: string;
  fee?: number;
  remark?: string;
}
