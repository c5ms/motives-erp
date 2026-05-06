import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export interface VasBomSkuDto {
  po?: string;
  garmentColor?: string;
  garmentSize?: string;
  totalQuantity?: number;
  bulkOrderItemIds?: Array<number>;
  code?: string;
  configuredMaterials?: Array<ConfiguredMaterial>;
}

export interface ConfiguredMaterial {
  vasBomItemId?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  status?: string;
  purpose?: string;
  quantity?: number;
  isPurchased?: boolean;
  remark?: string;
}
