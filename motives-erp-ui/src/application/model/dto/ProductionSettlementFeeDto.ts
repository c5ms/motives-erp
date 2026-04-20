export interface ProductionSettlementFeeDto {
  id?: number;
  settlementId?: number;
  shipmentId?: number;
  shipmentNo?: string;
  feeType?: string;
  amount?: number;
  remark?: string;
}
