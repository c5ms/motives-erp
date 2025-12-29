export default interface SettlementOrderFeeDetailDto {
  id?: number;
  version?: number;
  settlementOrderId?: number;
  settlementOrderItemId?: number;
  salesOrderId?: number;
  name?: string;
  type?: string;
  fee?: number;
  remark?: string;
}
