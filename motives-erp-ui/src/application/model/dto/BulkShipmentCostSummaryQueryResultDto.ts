import type { BulkShipmentCostSummaryItemDto } from './BulkShipmentCostSummaryItemDto'

export interface SpringPage<T> {
  content?: T[]
  totalElements?: number
  totalPages?: number
  number?: number
  size?: number
}

export interface BulkShipmentCostSummaryQueryResultDto {
  page?: SpringPage<BulkShipmentCostSummaryItemDto>
  companyNames?: string[]
  totalShipQuantity?: number
  totalMaterialCostUsd?: number
  totalProcessingCostUsd?: number
  totalShippingCostUsd?: number
  totalCostUsd?: number
  totalForeignExchange?: number
  totalProfit?: number
}