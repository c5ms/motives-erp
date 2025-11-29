import {SalesOrderStatus} from "@/application/common/enums";

export interface SalesOrderQuery {
  orderNo?: string;
  styleNo?: string;
  customerOrderNo?: string;
  customerId?: number;
  orderType?: string;
  status?: SalesOrderStatus;
}

