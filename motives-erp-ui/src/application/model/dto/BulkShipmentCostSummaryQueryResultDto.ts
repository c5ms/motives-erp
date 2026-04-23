import type { BulkShipmentCostSummaryItemDto } from './BulkShipmentCostSummaryItemDto'
import type { CompanyDto } from './CompanyDto'

export interface SpringPage<T> {
  content?: T[]
  totalElements?: number
  totalPages?: number
  number?: number
  size?: number
}

export interface BulkShipmentCostSummaryQueryResultDto {
  page?: SpringPage<BulkShipmentCostSummaryItemDto>
  companies?: CompanyDto[]
  totalShipQuantity?: number
  totalMaterialCostUsd?: number
  totalProcessingCostUsd?: number
  totalShippingCostUsd?: number
  totalCostUsd?: number
  totalForeignExchange?: number
  totalProfit?: number
}