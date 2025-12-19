import type SalesOrderBudget from "./SalesOrderBudget";
import type SalesOrderItemDto from "./SalesOrderItemDto";
import type SalesOrderSampleDto from "./SalesOrderSampleDto";
import type QuotationItemVo from "../vo/QuotationItemVo";

export default interface SalesOrderDto {
  id?: number;
  version?: number;
  no?: string;
  orderDate?: string | null;
  styleNo?: string;
  styleDescription?: string;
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
  quotation?: QuotationItemVo | null;
  quotationId?: number | null;
  quotationItemId?: number | null;
  planId?: number | null;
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
  scheduleStatus?:string;
  quotationStatus?: string;
  budgetStatus?: string;
  remark?: string;
  items?: SalesOrderItemDto[];
  samples?: SalesOrderSampleDto[];
  createAt?: string;
  updateAt?: string;
}

