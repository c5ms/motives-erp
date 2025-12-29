import type BulkOrderBudget from "./BulkOrderBudget.ts";
import type BulkOrderItemDto from "./BulkOrderItemDto.ts";
import type BulkOrderSampleDto from "./BulkOrderSampleDto.ts";
import type CustomerVo from "../vo/CustomerVo";
import type BulkQuotationItemVo from "../vo/BulkQuotationItemVo.ts";

export default interface BulkOrderDto {
  id?: number;
  version?: number;
  no?: string;
  orderDate?: string | null;
  styleNo?: string;
  styleDescription?: string;
  orderType?: string;
  customerOrderNo?: string;
  customerOrderItemNo?: string;
  budget?: BulkOrderBudget;
  unitPrice?: number | null;
  deliveryDate?: string | null;
  deliveryAddress?: string;
  image?: string;
  customerId?: number;
  customer?: CustomerVo;
  quotation?: BulkQuotationItemVo | null;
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
  items?: BulkOrderItemDto[];
  samples?: BulkOrderSampleDto[];
  createAt?: string;
  updateAt?: string;
}

