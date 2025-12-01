import type {MaterialVo} from "../vo/MaterialVo";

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
  consumption?: number;
  isColorSeparated?: boolean;
  isSizeSeparated?: boolean;
  isConsumptionSeparated?: boolean;
  lossRate?: number;
  demandQty?: number;
  sortNum?: number;
  colors?: any[];
  sizes?: any[];
  consumptions?: any[];
}

