import type { InvoiceMatchRequestItemInvoiceUsageDetailDto } from '@/application/model/dto/InvoiceMatchRequestItemInvoiceUsageDetailDto.ts';

export interface InvoiceMatchRequestItemDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  materialBatchId?: number;
  materialReceiptId?: number;
  settlementId?: number;
  invoiceDetails?: Array<InvoiceMatchRequestItemInvoiceUsageDetailDto>;
}
