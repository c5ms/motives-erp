import type { BulkMaterialCostDto } from '@/application/model/dto/BulkMaterialCostDto.ts';

export interface MaterialInvoiceCounterpartRegisterItemDto {
  id?: number;
  materialCostId?: number;
  materialCost?: Partial<BulkMaterialCostDto>;
  counterpartAmount?: number;
  remark?: string;
}
