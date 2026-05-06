import type { InvoiceItemDto } from '@/application/model/dto/InvoiceItemDto.ts';
import type { InvoiceReceiptUsageDetailDto } from '@/application/model/dto/InvoiceReceiptUsageDetailDto.ts';

export interface InvoiceDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  status?: string;
  invoiceNo?: string;
  invoiceDate?: string;
  buyName?: string;
  buyNo?: string;
  sellName?: string;
  sellNo?: string;
  amount?: number;
  tax?: number;
  taxRate?: number;
  items?: Array<InvoiceItemDto>;
  totalAmount?: number;
  matchedAmount?: number;
  surplusAmount?: number;
  remarks?: string;
  fileName?: string;
  usageDetails?: Array<InvoiceReceiptUsageDetailDto>;
}
