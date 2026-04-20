export type CostType = 'FABRIC' | 'ACCESSORY' | 'PROCESSING';

export interface BulkShipmentCostSummaryCompanyCostDto {
  id?: number;
  companyId?: number;
  companyName?: string;
  costType?: CostType;
  amount?: number;
  amountUsd?: number;
  currency?: string;
}
