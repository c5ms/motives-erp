import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface DeclarationElementDto {
  id?: number;
  version?: number;
  type?: string;
  styleId?: number;
  style?: Partial<StyleDto>;
  materialId?: number;
  material?: Partial<MaterialDto>;
  hsCode?: string;
  declarationName?: string;
  declarationElement?: string;
  unit?: string;
  domesticSource?: string;
  remark?: string;
  createAt?: string;
}
