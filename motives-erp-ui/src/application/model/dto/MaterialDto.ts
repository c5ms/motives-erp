import type SupplierVo from "../vo/SupplierVo";
import type MaterialPriceDto from "./MaterialPriceDto";

export default interface MaterialDto {
  id?: number;
  name?: string;
  category?: string;
  type?: string;
  supplierId?: number;
  supplierProductNo?: string;
  internalProductNo?: string;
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
  yarnCount?: string;
  density?: string;
  conversionRate?: number;
  remark?: string;
  status?: string;
  supplier?: SupplierVo;
  prices?: MaterialPriceDto[];
}

