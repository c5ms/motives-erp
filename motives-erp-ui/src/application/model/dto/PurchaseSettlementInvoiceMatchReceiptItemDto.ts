import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto.ts';

export interface PurchaseSettlementInvoiceMatchReceiptItemDto {
  requestId?: number;
  requestNo?: string;
  matchItemId?: number;
  settlementNo?: string;
  materialReceiptNo?: string;
  contractNo?: string;
  materialBatchId?: number;
  materialBatch?: Partial<MaterialBatchDto>;
  invoiceDetails?: Array<number>;
}
