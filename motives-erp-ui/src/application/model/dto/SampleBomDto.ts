import type { SampleBomSkuConfigDto } from './SampleBomSkuConfigDto'
import type { MaterialDto } from './MaterialDto'

export type SampleBomAcquireType = 'SELF_PURCHASE' | 'CUSTOMER_PROVIDED'
export type MaterialCategory = 'FABRIC' | 'ACCESSORY'
export type SampleBomReadySource = 'PURCHASED' | 'MANUAL'

export interface SampleBomDto {
  id?: number
  sampleOrderId?: number
  materialId?: number
  material?: MaterialDto
  category?: MaterialCategory
  purchaseConsumption?: number
  acquireType?: SampleBomAcquireType
  isSkuBased?: boolean
  skuConfigs?: SampleBomSkuConfigDto[]
  totalDemandQty?: number
  isReady?: boolean
  readySource?: SampleBomReadySource
  hasMaterialRequests?: boolean
  completedRequestCount?: number
  totalRequestCount?: number
  remark?: string
}