import type { BulkShipmentCostSummaryItemDto } from './BulkShipmentCostSummaryItemDto';

export interface SpringPage<T> {
  content?: T[];
  totalElements?: number;
  totalPages?: number;
  number?: number;
  size?: number;
}

export interface BulkShipmentCostSummaryQueryResultDto {
  page?: SpringPage<BulkShipmentCostSummaryItemDto>;
  companyNames?: string[];
}
