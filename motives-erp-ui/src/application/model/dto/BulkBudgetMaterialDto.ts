import type MaterialVo from "../vo/MaterialVo";

export default interface BulkBudgetMaterialDto {
  id?: number;
  version?: number;
  category?: string;
  styleNo?: string;
  part?: string;
  materialId?: number;
  material?: MaterialVo;
  specification?: string;
  composition?: string;
  width?: string;
  weight?: number;
  unit?: string;
  remark?: string;
  type?: string;
  name?: string;
  consumption?: number;
  lossRate?: number;
  unitPrice?: number;
  sortNum?: number;
  orderIds?: number[];
  amount?: number;
}

