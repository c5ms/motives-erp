import type { StyleVo } from '@/application/model/vo/StyleVo';
import type { MaterialVo } from '@/application/model/vo/MaterialVo';
import DeclarationElementType from '@/application/model/enums/DeclarationElementType';

export interface DeclarationElementDto {
  id?: number;
  version?: number;
  type?: string;
  styleId?: number;
  style?: StyleVo;
  materialId?: number;
  material?: MaterialVo;
  hsCode?: string;
  declarationName?: string;
  declarationElement?: string;
  unit?: string;
  domesticSource?: string;
  remark?: string;
  createAt?: string;
}
