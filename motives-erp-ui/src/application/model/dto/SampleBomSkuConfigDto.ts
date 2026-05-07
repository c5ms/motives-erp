import type { MaterialDto } from './MaterialDto'

export interface SampleBomSkuConfigDto {
  sampleOrderItemId?: number
  color?: string
  size?: string
  quantity?: number
  materialId?: number
  material?: MaterialDto
  demandQty?: number
}