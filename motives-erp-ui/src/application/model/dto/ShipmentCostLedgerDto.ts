export type ShipmentCostLedgerType = 'FABRIC' | 'ACCESSORY' | 'PROCESSING' | 'SHIPPING' | 'TAX' | 'COMMISSION' | 'INSPECTION' | 'OTHER'
export type ShipmentCostFeeType = 'FREIGHT' | 'ORIGIN_PORT_FEE' | 'DEST_PORT_FEE'
export type ShipmentProfitLedgerType = 'EXPORT' | 'SALES' | 'MARGIN'
export type GoodType = 'BULK' | 'MATERIAL'
export type OwnerType = 'COMPANY' | 'FACTORY'
export type CounterpartyType = 'COMPANY' | 'CUSTOMER' | 'SUPPLIER' | 'FACTORY'

export interface ShipmentCostLedgerDto {
  id?: number
  shipmentId?: number
  ownerCompanyId?: number
  ownerFactoryId?: number
  ownerType?: OwnerType
  ownerName?: string
  isOverseas?: boolean
  counterpartyCompanyId?: number
  counterpartyCustomerId?: number
  counterpartySupplierId?: number
  counterpartyFactoryId?: number
  counterpartyType?: CounterpartyType
  counterpartyName?: string
  costType?: ShipmentCostLedgerType
  feeTypeCate?: ShipmentCostFeeType
  goodType?: GoodType
  currency?: string
  amount?: number
  amountUsd?: number
  amountRmbWithoutTax?: number
  amountRmbWithTax?: number
  costDate?: string
  quantity?: number
}