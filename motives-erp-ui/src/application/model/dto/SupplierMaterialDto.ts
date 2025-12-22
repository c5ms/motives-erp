import type {SupplierVo} from "../vo/SupplierVo";

export default interface SupplierMaterialDto {
  id?: number;
  name?: string;
  category?: string;
  materialId?: number;
  subcategory?: string;
  supplierId?: number;
  supplierProductNo?: string;
  internalProductNo?: string;
  currency?: string;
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
  supplier?: SupplierVo;
}
