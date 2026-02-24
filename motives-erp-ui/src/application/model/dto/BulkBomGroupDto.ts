import type { BulkMaterialDto } from '@/application/model/dto/BulkMaterialDto.ts';
import type { BulkPlanSkuDto } from '@/application/model/dto/BulkPlanSkuDto.ts';

export interface BulkBomGroupDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  bomId?: number;
  customerId?: number;
  styleNo?: string;
  configByOrder?: boolean;
  configByColor?: boolean;
  configBySize?: boolean;
  isConsumptionSeparated?: boolean;
  isDefault?: boolean;
  skus?: Array<BulkPlanSkuDto>;
  materialCount?: number;
  materials?: Array<BulkMaterialDto>;
}