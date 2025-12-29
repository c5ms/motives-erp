import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export default interface BulkQuotationQuery {
  no?: string;
  customerId?: number;
  season?: string;
  styleNo?: string;
  productName?: string;
  status?: string;
}

