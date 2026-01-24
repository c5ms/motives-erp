import type BulkBomSkuDto from "./BulkBomSkuDto.ts";
import type BulkMaterialDto from "./BulkMaterialDto.ts";

export default interface BulkBomGroupDto {
  id?: number;
  version?: number;
  planId?: number;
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
