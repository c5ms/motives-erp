import type { BulkBomSkuDto } from '@/application/model/dto/BulkBomSkuDto.ts';
import type { BulkMaterialDto } from '@/application/model/dto/BulkMaterialDto.ts';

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
  skus?: Array<BulkBomSkuDto>;
  materialCount?: number;
  materials?: Array<BulkMaterialDto>;
}