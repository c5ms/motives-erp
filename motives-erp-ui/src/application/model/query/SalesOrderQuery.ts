import SysEnums from "@/application/model/dictionary/SysDictionary.ts";

export interface SalesOrderQuery {
  orderNo?: string;
  styleNo?: string;
  customerOrderNo?: string;
  customerId?: number;
  orderType?: string;
  status?: SysEnums.SalesOrderStatus;
}

