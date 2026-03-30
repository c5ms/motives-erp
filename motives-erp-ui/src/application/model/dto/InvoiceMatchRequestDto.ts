import type { InvoiceMatchRequestItemDto } from "@/application/model/dto/InvoiceMatchRequestItemDto.ts";
import type { InvoiceDto } from "@/application/model/dto/InvoiceDto.ts";
import type { MaterialPurchaseSettlementPickReceiptItemDto } from "@/application/model/dto/MaterialPurchaseSettlementPickReceiptItemDto.ts";
import type { SupplierDto } from "@/application/model/dto/SupplierDto.ts";

export interface InvoiceMatchRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  supplierId?: number;
  supplier?: SupplierDto;
  settlementTotalAmount?: number;
  invoiceTotalAmount?: number;
  matchedInvoiceTotalAmount?: number;
  invoiceIds?: number[];
  invoices?: InvoiceDto[];
  status?: string;
  items?: InvoiceMatchRequestItemDto[];
  pickReceiptItemRows?: MaterialPurchaseSettlementPickReceiptItemDto[];
}
