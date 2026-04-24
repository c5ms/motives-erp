import type { BulkShipmentCompanyCostDto } from './BulkShipmentCompanyCostDto'
import type { BulkShipmentCompanyShippingCostDto } from './BulkShipmentCompanyShippingCostDto'

export interface BulkShipmentCostSummaryItemDto {
  id?: number
  shipmentCostId?: number
  costId?: number
  costNo?: string
  budgetId?: number
  budgetNo?: string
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
  fabricCostUsd?: number
  accessoryCostUsd?: number
  domesticCostUsd?: number
  fabricCostRmb?: number
  accessoryCostRmb?: number
  processingCostRmbWithoutTax?: number
  processingCostRmbWithTax?: number
  portFeeRmb?: number
  transportFeeRmb?: number
  domesticCostRmb?: number
  commissionCost1Usd?: number
  commissionCost2Usd?: number
  taxCostUsd?: number
  otherCostUsd?: number
  foreignExchangeAmountUsd?: number
  profitUsd?: number
  profitRate?: number
  exchangeRates?: { currency?: string; rate?: number }[]
  companyCosts?: BulkShipmentCompanyCostDto[]
  companyShippingCosts?: BulkShipmentCompanyShippingCostDto[]
}