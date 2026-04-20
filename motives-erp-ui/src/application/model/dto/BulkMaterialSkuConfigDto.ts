import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export interface BulkMaterialSkuConfigDto {
  skuCode?: string;
  materialId?: number;
  material?: Partial<MaterialDto>;
}
