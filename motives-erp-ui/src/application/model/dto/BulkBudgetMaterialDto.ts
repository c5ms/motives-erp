import type MaterialVo from "../vo/MaterialVo";

export default interface BulkBudgetMaterialDto {
  id?: number;
  version?: number;
  category?: string;
  type?: string;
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
  amount?: number;
}

