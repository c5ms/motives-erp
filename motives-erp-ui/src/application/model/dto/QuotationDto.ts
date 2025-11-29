import type {QuotationItemDto} from "./QuotationItemDto";
import {QuotationStatus} from "@/application/model/enum/QuotationStatus.ts";

export interface QuotationDto {
  id?: number;
  version?: number;
  no?: string;
  departmentId?: number;
  customerId?: number;
  customerName?: string;
  season?: string;
  styleNo?: string;
  productName?: string;
  attachment?: string;
  remark?: string;
  quotationRound?: number;
  status?: QuotationStatus;
  items?: QuotationItemDto[];
}

