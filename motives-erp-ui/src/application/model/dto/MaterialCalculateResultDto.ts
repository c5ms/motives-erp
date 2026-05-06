import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto.ts';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto.ts';
import type { VasBomDto } from '@/application/model/dto/VasBomDto.ts';

export interface MaterialCalculateResultDto {
  vasBom?: Partial<VasBomDto>;
  materialRequests?: Array<MaterialRequestDto>;
  productionMaterialRequests?: Array<ProductionMaterialRequestDto>;
}
