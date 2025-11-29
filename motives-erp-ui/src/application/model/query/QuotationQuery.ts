import {QuotationStatus} from "@/application/model/enum/QuotationStatus.ts";

export interface QuotationQuery {
  no?: string;
  customerId?: number;
  season?: string;
  styleNo?: string;
  productName?: string;
  status?: QuotationStatus;
}

