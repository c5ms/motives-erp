import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export default interface BulkOrderQuery {
  no?: string;
  styleNo?: string;
  customerOrderNo?: string;
  customerId?: number;
  orderType?: string;
  status?: string;
}

