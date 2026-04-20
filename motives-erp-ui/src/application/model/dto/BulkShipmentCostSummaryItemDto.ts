import type { BulkShipmentCompanyCostDto } from './BulkShipmentCompanyCostDto'

export interface BulkShipmentCostSummaryItemDto {
  id?: number
  shipmentCostId?: number
  costId?: number
  costNo?: string
  costCreateBy?: number
  costCreateByName?: string
  costCreateByDeptName?: string
  customerId?: number
  customerShortName?: string
  styleId?: number
  styleNo?: string
  shipmentId?: number
  invoiceNo?: string
  orderPo?: string
  shipDate?: string
  emlHead?: string
  factoryName?: string
  shipQuantity?: number
  settlementCompanyName?: string
  materialCostUsd?: number
  processingCostUsd?: number
  shippingCostUsd?: number
  totalCostUsd?: number
  commissionCost1Usd?: number
  commissionCost2Usd?: number
  taxCostUsd?: number
  otherCostUsd?: number
  materialExportCostUsd?: number
  foreignExchangeAmountUsd?: number
  profitUsd?: number
  profitRate?: number
  companyCosts?: BulkShipmentCompanyCostDto[]
}