import {QuotationStatus} from "@/application/common/enums";

export interface QuotationQuery {
  no?: string;
  customerId?: number;
  season?: string;
  styleNo?: string;
  productName?: string;
  status?: QuotationStatus;
}

