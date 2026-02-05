import type SupplierVo from "../vo/SupplierVo";
import type CustomerVo from "../vo/CustomerVo";
import type MaterialPriceDto from "./MaterialPriceDto";

export default interface MaterialDto {
  id?: number;
  name?: string;
  category?: string;
  type?: number;
  path?: string;
  nature?: string;
  supplierId?: number;
  supplierArticle?: string;
  internalArticle?: string;
  customerArticle?: string;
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
  specification?: string;
  weight?: number;
  conversionRate?: number;
  minimumOrderQuantity?: number;
  productionCycleDays?: number;
  remark?: string;
  color?: string;
  colorEn?: string;
  price?: number;
  specialPrice?: boolean;
  exclusivePrice?: boolean;
  status?: string;
  supplier?: SupplierVo;
  customer?: CustomerVo;
  prices?: MaterialPriceDto[];
}

