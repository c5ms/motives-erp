import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialDevDetailDto {
  id?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  devCategory?: string;
  situationDescription?: string;
}
