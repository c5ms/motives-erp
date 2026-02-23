import type { SupplierVo } from "../vo/SupplierVo";
import type { CustomerVo } from "../vo/CustomerVo";
import type { MaterialRegisterOrderItemDto } from "./MaterialRegisterOrderItemDto";

export interface MaterialRegisterOrderDto {
  id?: number;
  version?: number;
  no?: string;
  status?: string;
  category?: string;
  type?: string;
  path?: string;
  nature?: string;
  supplierId?: number;
  supplierArticle?: string;
  customerArticle?: string;
  internalArticle?: string;
  source?: string;
  customerId?: number;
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
  weight?: number;
  conversionRate?: number;
  minimumOrderQuantity?: number;
  productionCycleDays?: number;
  remark?: string;
  items?: MaterialRegisterOrderItemDto[];
  supplier?: SupplierVo;
  customer?: CustomerVo;
}
