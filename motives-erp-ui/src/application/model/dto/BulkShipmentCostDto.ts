import type { BulkShipmentDto } from './BulkShipmentDto'
import type { BulkShipmentCostDetailDto } from './BulkShipmentCostDetailDto'
import type { StyleDto } from './StyleDto'
import type { CustomerDto } from './CustomerDto'
import type { CurrencyExchangeRateDto } from './CurrencyExchangeRateDto'
import type { OtherFeeSimpleDto } from './OtherFeeSimpleDto'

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
  commissionCost1?: number
  commissionCost2?: number
  /** 佣金比例1（百分比，如5表示5%） */
  commissionRate1?: number
  /** 佣金比例2（百分比，如5表示5%） */
  commissionRate2?: number
  totalCost?: number
  materialCostUsd?: number
  /** 加工成本（美元）汇总 */
  processingCostUsd?: number
  taxCostUsd?: number
  /** 美金成本合计（不含税）= 物料(扣税) + 加工(扣税) + 出运 */
  coreCostUsd?: number
  totalCostUsd?: number
  customsDeclarationDate?: string
  quotedGp?: number
  budgetGp?: number
  otherCost?: number
  /** 物料出口费用(USD)，自动汇总，分摊到出货单 */
  materialExportCostUsd?: number
  foreignExchangeAmount?: number
  profit?: number
  profitRate?: number
  totalShipQuantity?: number
  status?: string
  shipments?: Partial<BulkShipmentDto>[]
  shippingCostDetails?: BulkShipmentCostDetailDto[]
  otherFeeDetails?: OtherFeeSimpleDto[]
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
