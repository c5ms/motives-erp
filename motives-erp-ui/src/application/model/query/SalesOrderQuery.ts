import SysEnums from "@/application/model/SysEnums.ts";

export interface SalesOrderQuery {
  orderNo?: string;
  styleNo?: string;
  customerOrderNo?: string;
  customerId?: number;
  orderType?: string;
  status?: SysEnums.SalesOrderStatus;
}

