import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto.ts';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto.ts';

export interface SettlementReceiptGroupDto {
  receipt?: Partial<MaterialReceiptDto>;
  items?: Array<MaterialBatchDto>;
  totalSettledAmount?: number;
}
