import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export default interface QuotationQuery {
  no?: string;
  customerId?: number;
  season?: string;
  styleNo?: string;
  productName?: string;
  status?: SysDictionary.QuotationStatus;
}

