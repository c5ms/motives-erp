import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export interface SampleBomSkuConfigDto {
  sampleOrderItemId?: number;
  color?: string;
  size?: string;
  quantity?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  demandQty?: number;
}
