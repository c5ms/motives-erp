import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export default interface SalesOrderQuery {
  no?: string;
  styleNo?: string;
  customerOrderNo?: string;
  customerId?: number;
  orderType?: string;
  status?: SysDictionary.SalesOrderStatus;
}

