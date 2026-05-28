export interface ProductionSettlementFeeDto {
  id?: number;
  productionSettlementId?: number;
  shipmentId?: number;
  shipmentNo?: string;
  feeType?: string;
  amount?: number;
  remark?: string;
  includeInCost?: boolean;
}
