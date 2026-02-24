import type { BulkMaterialConsumptionDto } from '@/application/model/dto/BulkMaterialConsumptionDto.ts';
import type { BulkMaterialSkuConfigDto } from '@/application/model/dto/BulkMaterialSkuConfigDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export interface BulkMaterialDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  category?: string;
  name?: string;
  part?: string;
  materialId?: number;
  material?: Partial<MaterialDto>;
  acquireType?: string;
  remark?: string;
  progress?: BulkMaterialProgress;
  status?: string;
  quotationConsumption?: number;
  orderConsumption?: number;
  isConsumptionSeparated?: boolean;
  isSkuBased?: boolean;
  skuConfigs?: Array<BulkMaterialSkuConfigDto>;
  consumptions?: Array<BulkMaterialConsumptionDto>;
  customerMaterialCode?: string;
  isCustomerSpecified?: boolean;
  bomId?: number;
}