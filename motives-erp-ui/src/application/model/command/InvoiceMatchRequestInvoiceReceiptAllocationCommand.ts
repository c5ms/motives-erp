import type { InvoiceMatchRequestItemInvoiceUsageDetailDto } from '@/application/model/dto/InvoiceMatchRequestItemInvoiceUsageDetailDto.ts';

export interface InvoiceMatchRequestInvoiceReceiptAllocationCommand {
  materialBatchId?: number;
  invoiceDetails?: Array<InvoiceMatchRequestItemInvoiceUsageDetailDto>;
}
