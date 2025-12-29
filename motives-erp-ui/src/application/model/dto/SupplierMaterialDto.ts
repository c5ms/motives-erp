import type SupplierVo  from "../vo/SupplierVo";
import type MaterialVo from "../vo/MaterialVo";
import type SupplierMaterialPriceDto from "./SupplierMaterialPriceDto";

export default interface SupplierMaterialDto {
  id?: number;
  name?: string;
  category?: string;
  materialId?: number;
  type?: string;
  supplierId?: number;
  supplierProductNo?: string;
  internalProductNo?: string;
  unit?: string;
  invoiceName?: string;
  customsName?: string;
  specification?: string;
  composition?: string;
  color?: string;
  width?: string;
  gramWeight?: number;
  yarnCount?: string;
  density?: string;
  conversionRate?: number;
  status?: string;
  supplier?: SupplierVo;
  material?: MaterialVo;
  prices?: SupplierMaterialPriceDto[];
}
