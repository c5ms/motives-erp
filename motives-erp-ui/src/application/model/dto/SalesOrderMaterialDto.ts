import type {MaterialVo} from "../vo/MaterialVo";
import type {SalesOrderMaterialColorDto} from "./SalesOrderMaterialColorDto";
import type {SalesOrderMaterialSizeDto} from "./SalesOrderMaterialSizeDto";
import type {SalesOrderMaterialConsumptionDto} from "./SalesOrderMaterialConsumptionDto";

export interface SalesOrderMaterialDto {
  id?: number;
  version?: number;
  category?: string;
  part?: string;
  subcategory?: string;
  materialId?: number;
  material?: MaterialVo;
  specification?: string;
  composition?: string;
  width?: string;
  gramWeight?: number;
  unit?: string;
  acquireType?: string;
  orderId?: number;
  budgetPrice?: number;
  isOverBudget?: boolean;
  remark?: string;
  progress?: string;
  status?: string;
  isColorSeparated?: boolean;
  isSizeSeparated?: boolean;
  isConsumptionSeparated?: boolean;
  lossRate?: number;
  demandQty?: number;
  acquiredQty?: number;
  isCompleted?: boolean;
  sortNum?: number;
  color?: string;
  colors?: SalesOrderMaterialColorDto[];
  size?: string;
  sizes?: SalesOrderMaterialSizeDto[];
  consumption?: number;
  consumptions?: SalesOrderMaterialConsumptionDto[];
}

