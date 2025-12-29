import type BulkQuotationItemDto from "./BulkQuotationItemDto.ts";

export default interface BulkQuotationDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customerName?: string;
  season?: string;
  styleNo?: string;
  productName?: string;
  attachment?: string;
  remark?: string;
  quotationRound?: number;
  status?: string;
  items?: BulkQuotationItemDto[];
  createAt?: string;
  updateAt?: string;
}

