import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export interface SalesOrderQuery {
  no?: string;
  styleNo?: string;
  customerOrderNo?: string;
  customerId?: number;
  orderType?: string;
  status?: SysDictionary.SalesOrderStatus;
}

