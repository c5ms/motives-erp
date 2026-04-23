export type CostType = 'FABRIC' | 'ACCESSORY' | 'PROCESSING' | 'SHIPPING'
export type GoodType = 'BULK' | 'MATERIAL'

export interface BulkShipmentCompanyCostDto {
  id?: number
  shipmentId?: number
  companyId?: number
  companyName?: string
  isOverseas?: boolean
  costType?: CostType
  amount?: number
  amountUsd?: number
  amountRmbWithoutTax?: number
  amountRmbWithTax?: number
  currency?: string
  feeTypeCate?: string
  goodType?: GoodType
}