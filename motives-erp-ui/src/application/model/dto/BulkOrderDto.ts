import type BulkOrderBudget from "./BulkOrderBudget.ts";
import type BulkOrderItemDto from "./BulkOrderItemDto.ts";
import type BulkOrderSampleDto from "./BulkOrderSampleDto.ts";
import type CustomerVo from "../vo/CustomerVo";
import type BulkQuotationItemVo from "../vo/BulkQuotationItemVo.ts";
import type BulkPlanVo from "@/application/model/vo/BulkPlanVo.ts";

export default interface BulkOrderDto {
  id?: number;
  version?: number;
  no?: string;
  orderDate?: string | null;
  styleNo?: string;
  styleDescription?: string;
  customerOrderNo?: string;
  customerOrderItemNo?: string;
  budget?: BulkOrderBudget;
  bulkPlan?: BulkPlanVo;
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
  mainFabric?: string;
  status?: string;
  scheduleStatus?: string;
  quotationStatus?: string;
  budgetStatus?: string;
  remark?: string;
  items?: BulkOrderItemDto[];
  samples?: BulkOrderSampleDto[];
  createAt?: string;
  updateAt?: string;
}

