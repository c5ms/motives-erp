export interface BulkOrderScheduleSummaryDto {
  totalScheduleQty?: number;
  totalProducedQty?: number;
  totalDeliveredQty?: number;
  factories?: Array<FactorySummary>;
}

export interface FactorySummary {
  factoryId?: number;
  factoryName?: string;
  scheduleQty?: number;
  status?: string;
}
