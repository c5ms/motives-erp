import type MaterialVo from "../vo/MaterialVo";
import type BulkMaterialColorDto from "./BulkMaterialColorDto.ts";
import type BulkMaterialSizeDto from "./BulkMaterialSizeDto.ts";
import type BulkMaterialConsumptionDto from "./BulkMaterialConsumptionDto.ts";

export default interface BulkMaterialDto {
  id?: number;
  version?: number;
  category?: string;
  name?: string;
  part?: string;
  type?: string;
  materialId?: number;
  material?: MaterialVo;
  acquireType?: string;
  remark?: string;
  progress?: string;
  status?: string;
  isColorSeparated?: boolean;
  isSizeSeparated?: boolean;
  isConsumptionSeparated?: boolean;
  lossRate?: number;
  color?: string;
  colors?: BulkMaterialColorDto[];
  size?: string;
  sizes?: BulkMaterialSizeDto[];
  consumption?: number;
  consumptions?: BulkMaterialConsumptionDto[];
}

