import type SupplierVo from "../vo/SupplierVo";
import type CustomerVo from "../vo/CustomerVo";
import type MaterialPriceDto from "./MaterialPriceDto";

export default interface MaterialDto {
  id?: number;
  name?: string;
  category?: string;
  type?: number;
  path: string;
  nature?: string;
  supplierId?: number;
  supplierMaterialNo?: string;
  internalMaterialNo?: string;
  customerMaterialNo?: string;
  source?: string;
  customerId?: number;
  purchaseUnit?: string;
  purchasePrice?: string;
  purchaseCurrency?: string;
  baseUnit?: string;
  invoiceName?: string;
  customsName?: string;
  specification?: string;
  composition?: string;
  width?: string;
  weight?: number;
  conversionRate?: number;
  remark?: string;
  color?: string;
  specialPrice?: boolean;
  status?: string;
  supplier?: SupplierVo;
  customer?: CustomerVo;
  prices?: MaterialPriceDto[];
}

