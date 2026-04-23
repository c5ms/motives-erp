export type FeeTypeCate = '运费' | '启运港费用' | '目的港费用'
export type GoodType = 'BULK' | 'MATERIAL'

export interface BulkShipmentCompanyShippingCostDto {
  companyId?: number
  feeTypeCate?: FeeTypeCate
  goodType?: GoodType
  amountUsd?: number
}