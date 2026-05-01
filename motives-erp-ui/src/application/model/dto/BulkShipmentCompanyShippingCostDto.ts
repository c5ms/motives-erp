export type CostType = 'FREIGHT' | 'ORIGIN_PORT_FEE' | 'DEST_PORT_FEE'
export type GoodType = 'BULK' | 'MATERIAL'
export type ShipmentCostType = 'FABRIC' | 'ACCESSORY' | 'PROCESSING' | 'FORWARDER_FEE'

export interface BulkShipmentCompanyShippingCostDto {
  companyId?: number
  costType?: ShipmentCostType
  feeTypeCate?: CostType
  goodType?: GoodType
  amountUsd?: number
}