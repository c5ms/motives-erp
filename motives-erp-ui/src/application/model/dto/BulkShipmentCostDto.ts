import type { BulkShipmentDto } from './BulkShipmentDto'
import type { BulkShipmentCostDetailDto } from './BulkShipmentCostDetailDto'
import type { StyleDto } from './StyleDto'
import type { CustomerDto } from './CustomerDto'
import type { CurrencyExchangeRateDto } from './CurrencyExchangeRateDto'

interface Allow {
  allow: boolean
  reason?: string
}

export interface BulkShipmentCostDto {
  id?: number
  no?: string
  styleId?: number
  style?: Partial<StyleDto>
  customerId?: number
  customer?: Partial<CustomerDto>
  materialCost?: number
  processingCost?: number
  shippingCost?: number
  commissionCost?: number
  totalCost?: number
  materialCostUsd?: number
  taxCostUsd?: number
  processingCostUsd?: number
  /** 美金成本合计（不含税）= 物料(扣税) + 加工(扣税) + 出运 */
  coreCostUsd?: number
  totalCostUsd?: number
  customsDeclarationDate?: string
  quotedGp?: number
  budgetGp?: number
  otherCost?: number
  foreignExchangeAmount?: number
  profit?: number
  profitRate?: number
  totalShipQuantity?: number
  status?: string
  shipments?: Partial<BulkShipmentDto>[]
  shippingCostDetails?: BulkShipmentCostDetailDto[]
  exchangeRates?: CurrencyExchangeRateDto[]
  version?: number
  createAt?: string
  $action?: {
    edit?: Allow
    submit?: Allow
    revoke?: Allow
    delete?: Allow
  }
}
