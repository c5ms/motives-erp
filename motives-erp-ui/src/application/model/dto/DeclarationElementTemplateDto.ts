import type { StyleVo } from '@/application/model/vo/StyleVo'
import type { MaterialVo } from '@/application/model/vo/MaterialVo'
import type { DeclarationElementType } from '@/application/model/enums/DeclarationElementType'

export interface DeclarationElementTemplateDto {
  id?: number
  version?: number
  type?: DeclarationElementType
  styleId?: number
  style?: StyleVo
  materialId?: number
  material?: MaterialVo
  hsCode?: string
  declarationName?: string
  declarationElement?: string
  unit?: string
  domesticSource?: string
  remark?: string
  createAt?: string
}
