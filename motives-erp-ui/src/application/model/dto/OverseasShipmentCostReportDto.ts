import type { CompanyDto } from '@/application/model/dto/CompanyDto';
import type { OverseasShipmentCostReportItemDto } from '@/application/model/dto/OverseasShipmentCostReportItemDto';

export interface OverseasShipmentCostReportDto {
  items?: Array<OverseasShipmentCostReportItemDto>;
  companies?: Array<CompanyDto>;
  totalShipQuantity?: number;
  totalMaterialCostUsd?: number;
  totalProcessingCostUsd?: number;
  totalShippingCostUsd?: number;
  totalCostUsd?: number;
  totalTaxCostUsd?: number;
  totalCommissionCost1Usd?: number;
  totalCommissionCost2Usd?: number;
  totalOtherCostUsd?: number;
  totalForeignExchangeUsd?: number;
  totalProfitUsd?: number;
  avgProfitRate?: number;
}