import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { FinancialCostReportItemDto } from '@/application/model/dto/FinancialCostReportItemDto.ts';

export interface FinancialCostReportDto {
  items?: Array<FinancialCostReportItemDto>;
  companies?: Array<CompanyDto>;
  totalShipQuantity?: number;
  totalMaterialCostUsd?: number;
  totalProcessingCostUsd?: number;
  totalShippingCostUsd?: number;
  totalCostUsd?: number;
  totalForeignExchange?: number;
  totalProfit?: number;
}
