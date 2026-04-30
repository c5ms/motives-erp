export type ShipmentCostFeeType = 'FREIGHT' | 'ORIGIN_PORT_FEE' | 'DEST_PORT_FEE'
export type GoodType = 'BULK' | 'MATERIAL'
export type ShipmentCostLedgerType = 'FABRIC' | 'ACCESSORY' | 'PROCESSING' | 'SHIPPING'

export interface BulkShipmentCompanyShippingCostDto {
  companyId?: number
  costType?: ShipmentCostLedgerType
  feeTypeCate?: ShipmentCostFeeType
  goodType?: GoodType
  amountUsd?: number
}