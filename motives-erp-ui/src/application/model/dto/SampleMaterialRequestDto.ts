import type { SampleMaterialPurchaseStatus, SampleMaterialReceiveStatus } from '../enums/SampleMaterialPurchaseStatus'

export type SampleMaterialRequestType = 'SAMPLE_BUY' | 'SAMPLE_CUSTOM' | 'CUSTOMER_PROVIDED'
export type MaterialCategory = 'FABRIC' | 'ACCESSORY'

export interface SampleMaterialRequestDto {
  id?: number
  no?: string
  sampleOrderId?: number
  sampleOrderNo?: string
  sampleBomId?: number
  requestType?: SampleMaterialRequestType
  materialId?: number
  materialName?: string
  materialCode?: string
  category?: MaterialCategory
  unit?: string
  purchaseConsumption?: number
  demandQty?: number
  purchaseQty?: number
  purchaseDiff?: number
  isOverPurchase?: boolean
  receivedQty?: number
  supplierId?: number
  supplierName?: string
  unitPrice?: number
  currency?: string
  purchaseAmount?: number
  expectedDate?: string
  purchaseDate?: string
  receivedDate?: string
  purchaseStatus?: SampleMaterialPurchaseStatus
  receiveStatus?: SampleMaterialReceiveStatus
  remark?: string
}