import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export interface MaterialConsumptionDto {
  id?: number;
  materialRequestId?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  purpose?: string;
  receivedQty?: number;
  expectedConsumeQty?: number;
  expectedRemainQty?: number;
  actualRemainQty?: number;
  actualConsumeQty?: number;
  businessRemark?: string;
  factoryRemark?: string;
  productionConsumption?: number;
}
