import type SupplierVo from "@/application/model/vo/SupplierVo.ts";
import type CustomerVo from "@/application/model/vo/CustomerVo.ts";

export default interface MaterialVo {
  id?: number;
  name?: string;
  code?: string;
  category?: string;
  type?: string;
  path: string;
  source?: string;
  supplierId?: number;
  supplier?: SupplierVo;
  supplierArticle?: string;
  internalArticle?: string;
  customerArticle?: string;
  customerId?: number;
  customer?: CustomerVo;
  purchaseUnit?: string;
  purchaseCurrency?: string;
  baseUnit?: string;
  invoiceName?: string;
  invoiceNameEn?: string;
  technique?: string;
  construction?: string;
  density?: string;
  composition?: string;
  compositionEn?: string;
  color?: string;
  colorEn?: string;
  specification?: string;
  weight?: number;
  conversionRate?: number;
  minimumOrderQuantity?: number;
  productionCycleDays?: number;
  remark?: string;
  price?: number;
  specialPrice?: boolean;
  exclusivePrice?: boolean;
  status?: string;
}

