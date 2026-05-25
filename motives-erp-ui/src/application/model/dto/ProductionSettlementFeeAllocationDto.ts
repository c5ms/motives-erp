export interface ProductionSettlementFeeAllocationDto {
  id?: number;
  productionSettlementId?: number;
  shipmentId?: number;
  otherFeeId?: number;
  amount?: number;
  remark?: string;
}
