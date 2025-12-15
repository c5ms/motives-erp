import type QuotationItemDto from "./QuotationItemDto";

export default interface QuotationDto {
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
  items?: QuotationItemDto[];
  createAt?: string;
  updateAt?: string;
}

