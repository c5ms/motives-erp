import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export interface BulkBudgetMaterialDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  category?: string;
  styleNo?: string;
  part?: string;
  materialId?: number;
  material?: Partial<MaterialDto>;
  specification?: string;
  composition?: string;
  width?: string;
  weight?: number;
  unit?: string;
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