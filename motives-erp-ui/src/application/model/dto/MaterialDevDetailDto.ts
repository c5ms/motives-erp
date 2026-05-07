import type { MaterialDto } from './MaterialDto'
import type { SupplierDto } from './SupplierDto'

export interface MaterialDevDetailDto {
  id?: number
  materialId?: number
  material?: MaterialDto
  supplierId?: number
  supplier?: SupplierDto
  devCategory?: string
  situationDescription?: string
}