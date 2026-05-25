import type { AmoebaConsolidatedCostReportItemDto } from '@/application/model/dto/AmoebaConsolidatedCostReportItemDto';

export interface AmoebaConsolidatedCostReportDto {
  items?: Array<AmoebaConsolidatedCostReportItemDto>;
  totalShipQuantity?: number;
  totalFabricFeeUsd?: number;
  totalAccessoryFeeUsd?: number;
  totalProcessingFeeUsd?: number;
  totalTransportFeeUsd?: number;
  totalTaxFeeUsd?: number;
  totalCommissionFeeUsd?: number;
  totalOtherFeeUsd?: number;
  totalCostUsd?: number;
  totalForeignExchangeUsd?: number;
  totalProfitUsd?: number;
  avgProfitRate?: number;
}