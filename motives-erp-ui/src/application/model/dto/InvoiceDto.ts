import type {InvoiceItemDto} from "@/application/model/dto/InvoiceItemDto.ts";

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

  items?: InvoiceItemDto[];

  totalPrice?: number;
  surplusAmount?: number;
  remarks?: string;
  fileName?: string;
}
