export interface TariffSettlementFeeDto {
  id?: number;
  version?: number;
  tariffSettlementId?: number;
  shipmentId?: number;
  shipmentNo?: string;
  feeType?: string;
  amount?: number;
  remark?: string;
}