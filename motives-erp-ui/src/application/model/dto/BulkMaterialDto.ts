import type { MaterialVo } from "../vo/MaterialVo";
import type { BulkMaterialConsumptionDto } from "./BulkMaterialConsumptionDto.ts";
import type { BulkMaterialSkuConfigDto } from "./BulkMaterialSkuConfigDto.ts";

export interface BulkMaterialDto {
  id?: number;
  version?: number;
  category?: string;
  name?: string;
  part?: string;
  materialId?: number;
  material?: MaterialVo;
  acquireType?: string;
  remark?: string;
  progress?: string;
  status?: string;
  isConsumptionSeparated?: boolean;
  isSkuBased?: boolean;
  lossRate?: number;
  skuConfigs?: BulkMaterialSkuConfigDto[];
  orderConsumption?: number;
  quotationConsumption?: number;
  consumptions?: BulkMaterialConsumptionDto[];
  customerMaterialCode?: string;
  isCustomerSpecified?: boolean;
  bomId?: number;
}

