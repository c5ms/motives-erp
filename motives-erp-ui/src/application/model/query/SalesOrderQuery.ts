import {SalesOrderStatus} from "@/application/model/enum/SalesOrderStatus.ts";

export interface SalesOrderQuery {
  orderNo?: string;
  styleNo?: string;
  customerOrderNo?: string;
  customerId?: number;
  orderType?: string;
  status?: SalesOrderStatus;
}

