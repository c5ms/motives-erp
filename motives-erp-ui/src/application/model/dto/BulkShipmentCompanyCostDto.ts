export type CostType = 'FABRIC' | 'ACCESSORY' | 'PROCESSING' | 'SHIPPING'

export interface BulkShipmentCompanyCostDto {
  id?: number
  shipmentId?: number
  companyId?: number
  companyName?: string
  costType?: CostType
  amount?: number
  amountUsd?: number
  currency?: string
}