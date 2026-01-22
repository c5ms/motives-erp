import type BulkPlanSkuDto from "./BulkPlanSkuDto.ts";
import type BulkMaterialDto from "./BulkMaterialDto.ts";

export default interface BulkBomDto {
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
  skus?: BulkPlanSkuDto[];
  materialCount?: number;
  materials?: BulkMaterialDto[];
}
