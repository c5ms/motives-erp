import type MaterialVo from "../vo/MaterialVo";

export default interface BulkBudgetMaterialDto {
  id?: number;
  version?: number;
  category?: string;
  part?: string;
  materialId?: number;
  material?: MaterialVo;
  remark?: string;
  name?: string;
  consumption?: number;
  materialCode?: string;
  materialName?: string;
  materialColor?: string;
  materialSpecification?: string;
  useUnit?: string;
  conversionRate?: number;
  purchasePrice?: number;
  purchaseCurrency?: string;
  amountExcludingTax?: number;
  amountIncludingTax?: number;
  usdAmountExcludingTax?: number;
  usdAmountIncludingTax?: number;
  taxRate?: number;
}

