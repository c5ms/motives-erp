import type { DomesticShipmentCostReportItemDto } from '@/application/model/dto/DomesticShipmentCostReportItemDto';

export interface DomesticShipmentCostReportDto {
  items?: Array<DomesticShipmentCostReportItemDto>;
  totalShipQuantity?: number;
  totalFabricCostRmb?: number;
  totalAccessoryCostRmb?: number;
  totalProcessingCostRmb?: number;
  totalPortFeeRmb?: number;
  totalTransportFeeRmb?: number;
  totalDomesticCostRmb?: number;
  totalDomesticCostUsd?: number;
}