import type SupplierVo  from "../vo/SupplierVo";
import type MaterialVo from "../vo/MaterialVo";
import type SupplierMaterialPrice from "./SupplierMaterialPrice";

export default interface SupplierMaterialDto {
  id?: number;
  name?: string;
  category?: string;
  materialId?: number;
  subcategory?: string;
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
  conversionRate?: number;
  status?: string;
  latestPrice?: SupplierMaterialPrice;
  supplier?: SupplierVo;
  material?: MaterialVo;
}
