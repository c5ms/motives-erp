import type { BulkBomSkuDto } from "./BulkBomSkuDto.ts";
import type { BulkMaterialDto } from "./BulkMaterialDto.ts";

export interface BulkBomGroupDto {
  id?: number;
  version?: number;
  bomId?: number;
  customerId?: number;
  styleNo?: string;
  configByOrder?: boolean;
  configByColor?: boolean;
  configBySize?: boolean;
  isConsumptionSeparated?: boolean;
  isDefault?: boolean;
  skus?: BulkBomSkuDto[];
  materialCount?: number;
  materials?: BulkMaterialDto[];
}
