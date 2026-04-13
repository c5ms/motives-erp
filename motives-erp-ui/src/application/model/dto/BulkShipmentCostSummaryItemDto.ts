import type { BulkShipmentCostSummaryCompanyCostDto } from './BulkShipmentCostSummaryCompanyCostDto'

export interface BulkShipmentCostSummaryItemDto {
  id?: number
  costId?: number
  costNo?: string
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
  exchangeRate?: number
  companyName?: string
  fabricCostUsd?: number
  accessoryCostUsd?: number
  fabricCostRmb?: number
  accessoryCostRmb?: number
  processingCostUsd?: number
  processingCostRmb?: number
  processingCostWithTaxRmb?: number
  totalUsdCost?: number
  totalRmbCost?: number
  shippingCostUsd?: number
  domesticFreightRmb?: number
  foreignFreightUsd?: number
  originPortFeeRmb?: number
  originPortFeeUsd?: number
  destPortFeeRmb?: number
  destPortFeeUsd?: number
  taxCostUsd?: number
  otherCostUsd?: number
  foreignExchangeAmountUsd?: number
  profitUsd?: number
  profitRate?: number
  companyCosts?: BulkShipmentCostSummaryCompanyCostDto[]
}