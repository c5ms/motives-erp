import type { InvoiceDto } from '@/application/model/dto/InvoiceDto.ts';
import type { InvoiceMatchRequestItemDto } from '@/application/model/dto/InvoiceMatchRequestItemDto.ts';
import type { PurchaseSettlementPickReceiptItemDto } from '@/application/model/dto/PurchaseSettlementPickReceiptItemDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface InvoiceMatchRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  settlementTotalAmount?: number;
  invoiceTotalAmount?: number;
  matchedInvoiceTotalAmount?: number;
  invoiceIds?: Array<number>;
  invoices?: Array<InvoiceDto>;
  status?: string;
  items?: Array<InvoiceMatchRequestItemDto>;
  pickBatchRows?: Array<PurchaseSettlementPickReceiptItemDto>;
}
