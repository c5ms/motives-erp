import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto.ts';

export interface PurchaseSettlementPickReceiptItemDto {
  materialBatchId?: number;
  settlementId?: number;
  settlementNo?: string;
  materialReceiptId?: number;
  materialReceiptNo?: string;
  contractNo?: string;
  materialBatch?: Partial<MaterialBatchDto>;
}
