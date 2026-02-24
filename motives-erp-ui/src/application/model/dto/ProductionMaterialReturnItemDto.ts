import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export interface ProductionMaterialReturnItemDto {
  id?: number;
  inventoryId?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  receivedQty?: number;
  expectedConsumeQty?: number;
  expectedRemainQty?: number;
  actualRemainQty?: number;
  actualConsumeQty?: number;
  businessRemark?: string;
  factoryRemark?: string;
}