import type {SalesOrderBudget} from "./SalesOrderBudget";
import type {SalesOrderItemDto} from "./SalesOrderItemDto";
import type {SalesOrderSampleDto} from "./SalesOrderSampleDto";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export interface SalesOrderDto {
  id?: number;
  version?: number;
  orderNo?: string;
  orderDate?: string | null;
  styleNo?: string;
  orderType?: string;
  customerOrderNo?: string;
  customerOrderItemNo?: string;
  budget?: SalesOrderBudget;
  unitPrice?: number | null;
  deliveryDate?: string | null;
  deliveryAddress?: string;
  image?: string;
  customerId?: number;
  customerName?: string;
  quotationId?: number | null;
  executionId?: number | null;
  productName?: string;
  currency?: string;
  unit?: string;
  sizes?: string[];
  colors?: string[];
  totalQuantity?: number | null;
  season?: string;
  incoterms?: string;
  paymentMethod?: string;
  status?: string;
  remark?: string;
  items?: SalesOrderItemDto[];
  samples?: SalesOrderSampleDto[];
}

