import SysEnums from "@/application/model/dictionary/SysDictionary.ts";

export interface QuotationQuery {
  no?: string;
  customerId?: number;
  season?: string;
  styleNo?: string;
  productName?: string;
  status?: SysEnums.QuotationStatus;
}

