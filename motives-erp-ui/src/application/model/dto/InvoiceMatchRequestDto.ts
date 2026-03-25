import type { InvoiceMatchRequestItemDto } from "@/application/model/dto/InvoiceMatchRequestItemDto.ts";
import type { SupplierDto } from "@/application/model/dto/SupplierDto.ts";

export interface InvoiceMatchRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  supplierId?: number;
  supplier?: SupplierDto;
  receiptTotalAmount?: number;
  invoiceTotalAmount?: number;
  invoiceIds?: number[];
  settlementItemIds?: number[];
  status?: string;
  items?: InvoiceMatchRequestItemDto[];
}
