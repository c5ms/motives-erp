export type CostType = 'FABRIC_RAW' | 'FABRIC_MARKUP' | 'ACCESSORY_RAW' | 'ACCESSORY_MARKUP' | 'PROCESSING_RAW' | 'PROCESSING_MARKUP' | 'FORWARDER_FEE' | 'TAX' | 'COMMISSION' | 'OTHER'
export type FeeType = 'OCEAN_FREIGHT' | 'AIR_FREIGHT' | 'INTERNATIONAL_LAND_FREIGHT' | 'CONTAINER_MODIFICATION_FEE' |
  'ORIGIN_PORT_MISC_FEE' | 'CUSTOMS_CLEARANCE_FEE' | 'INSURANCE_FEE' | 'YARD_LOADING_FEE' | 'INLAND_TRUCKING_FEE' | 'ABNORMAL_FEE' | 'OTHER_MISC_FEE' |
  'DEMURRAGE_FEE' | 'DEST_STORAGE_FEE' | 'DEST_PORT_MISC_FEE' | 'CHASSIS_FEE' |
  'INSPECTION_FEE' | 'TESTING_FEE' | 'EXPRESS_FEE' | 'OTHER'
export type ProfitType = 'MATERIAL_EXPORT' | 'BULK_EXPORT' | 'BULK_SALES' | 'BULK_MARGIN'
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
  costType?: CostType
  feeType?: FeeType
  goodType?: GoodType
  currency?: string
  amount?: number
  amountUsd?: number
  amountRmbWithoutTax?: number
  amountRmbWithTax?: number
  costDate?: string
}