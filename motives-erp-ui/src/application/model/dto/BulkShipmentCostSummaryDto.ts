import type { BulkShipmentCostSummaryItemDto } from './BulkShipmentCostSummaryItemDto';

export interface BulkShipmentCostSummaryDto {
  id?: number;
  shipmentCostId?: number;
  totalCostUsd?: number;
  foreignExchangeAmount?: number;
  profit?: number;
  profitRate?: number;
  items?: BulkShipmentCostSummaryItemDto[];
}
