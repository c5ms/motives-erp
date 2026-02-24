import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export interface MaterialPurchaseContractSummaryDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  materialId?: number;
  material?: Partial<MaterialDto>;
  quantity?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
}