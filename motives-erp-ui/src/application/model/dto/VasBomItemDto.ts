import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export interface VasBomItemDto {
  id?: number;
  version?: number;
  vasBomId?: number;
  skuCode?: string;
  materialId?: number;
  material?: Partial<MaterialDto>;
  status?: string;
  purpose?: string;
  quantity?: number;
  isPurchased?: boolean;
  remark?: string;
}
