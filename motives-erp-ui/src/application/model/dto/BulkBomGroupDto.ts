import type { BulkBomSkuDto } from '@/application/model/dto/BulkBomSkuDto.ts';
import type { BulkMaterialDto } from '@/application/model/dto/BulkMaterialDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface BulkBomGroupDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  bomId?: number;
  customerId?: number;
  styleId?: number;
  style?: Partial<StyleDto>;
  configByOrder?: boolean;
  configByColor?: boolean;
  configBySize?: boolean;
  isConsumptionSeparated?: boolean;
  isDefault?: boolean;
  skus?: Array<BulkBomSkuDto>;
  materialCount?: number;
  materials?: Array<BulkMaterialDto>;
}